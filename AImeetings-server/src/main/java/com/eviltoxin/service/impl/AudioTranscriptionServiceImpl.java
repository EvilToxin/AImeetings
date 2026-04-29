package com.eviltoxin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eviltoxin.constant.MessageConstant;
import com.eviltoxin.context.BaseContext;
import com.eviltoxin.controller.NotificationController;
import com.eviltoxin.dto.AudioTranscriptionDTO;
import com.eviltoxin.entity.AudioTranscriptionMinutes;
import com.eviltoxin.entity.MeetingAudio;
import com.eviltoxin.exception.MeetingErrorException;
import com.eviltoxin.mapper.AudioTranscriptionMapper;
import com.eviltoxin.mapper.MeetingAudioMapper;
import com.eviltoxin.service.AliyunSpeechService;
import com.eviltoxin.service.AudioTranscriptionService;
import com.eviltoxin.vo.AudioTranscriptionVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class AudioTranscriptionServiceImpl implements AudioTranscriptionService {

    @Autowired
    private AudioTranscriptionMapper audioTranscriptionMapper;
    @Autowired
    private MeetingAudioMapper meetingAudioMapper;
    @Autowired
    private AliyunSpeechService aliyunSpeechService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取录音转写
     */
    public AudioTranscriptionVO getAudioTranscription(Long audioId){
        AudioTranscriptionVO vo = audioTranscriptionMapper.getAudioTranscription(audioId, BaseContext.getCurrentId());

        if (vo == null || vo.getTranscriptionContent() == null) {
            return null;
        }
        // 执行数据清洗
        Map<String, Object> cleanedData = cleanTranscriptionData(vo.getTranscriptionContent());

        // 将清洗后的 JSON 数组字符串放回 transcriptionContent
        vo.setTranscriptionContent((String) cleanedData.get("formattedText"));

        // 将发言人列表放入 speakers 字段
        vo.setSpeakers((String) cleanedData.get("speakers"));
        return vo;
    }

    /**
     * 编辑录音转写
     */
    public void updateAudioTranscription(AudioTranscriptionDTO audioTranscriptionDTO){
        try{
            audioTranscriptionMapper.updateAudioTranscription(audioTranscriptionDTO, BaseContext.getCurrentId());
        }catch (Exception e){
            throw new MeetingErrorException(MessageConstant.TRANSCRIPTION_UPDATE_FAILED);
        }
    }

    /**
     * 触发录音转写
     */
    public AudioTranscriptionVO triggerAudioTranscription(Long audioId){
        // 查询音频文件路径
        LambdaQueryWrapper<MeetingAudio> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MeetingAudio::getAudioId, audioId)
                .eq(MeetingAudio::getIsDeleted, false);
        MeetingAudio meetingAudio = meetingAudioMapper.selectOne(queryWrapper);

        if (meetingAudio == null) {
            throw new MeetingErrorException(MessageConstant.AUDIO_NOT_EXIST);
        }

        // 确保数据库里有这条记录（调用独立的事务方法）
        ensureTranscriptionRecord(audioId);

        // 异步调用语音识别
        asyncTranscribe(audioId, meetingAudio.getFilePath());

        // 立即返回空结果（状态为转写中）
        return AudioTranscriptionVO.builder()
                .transcriptionContent("")
                .transcriptionStatus(1)
                .build();
    }




    /**
     * 确保转写记录存在（独立事务，保证原子性）
     */
    @Transactional
    public void ensureTranscriptionRecord(Long audioId) {
        LambdaQueryWrapper<AudioTranscriptionMinutes> query = new LambdaQueryWrapper<>();
        query.eq(AudioTranscriptionMinutes::getAudioId, audioId)
                .eq(AudioTranscriptionMinutes::getIsDeleted, false);

        // 如果不存在则插入
        if (audioTranscriptionMapper.selectCount(query) == 0) {
            AudioTranscriptionMinutes transcription = AudioTranscriptionMinutes.builder()
                    .audioId(audioId)
                    .transcriptionStatus(0)
                    .minutesStatus(0)
                    .isDeleted(false)
                    .build();
            audioTranscriptionMapper.insert(transcription);
        }
    }

    /**
     * 异步执行语音转写
     */
    @Async
    public void asyncTranscribe(Long audioId, String audioFilePath) {
        try {
            // 一进异步线程，立马把状态改成 1（转写中）
            LambdaQueryWrapper<AudioTranscriptionMinutes> query = new LambdaQueryWrapper<>();
            query.eq(AudioTranscriptionMinutes::getAudioId, audioId)
                    .eq(AudioTranscriptionMinutes::getIsDeleted, false);
            AudioTranscriptionMinutes transcription = audioTranscriptionMapper.selectOne(query);

            if (transcription != null) {
                transcription.setTranscriptionStatus(1);
                transcription.setTranscriptionLastTime(LocalDateTime.now());
                audioTranscriptionMapper.updateById(transcription);
            }

            // 调用阿里云语音识别
            String jsonResult = aliyunSpeechService.submitTranscriptionTask(audioFilePath);

            if (transcription != null) {
                transcription.setTranscriptionContent(jsonResult);
                transcription.setTranscriptionStatus(2);
                transcription.setTranscriptionLastTime(LocalDateTime.now());
                audioTranscriptionMapper.updateById(transcription);

                // 广播通知：任务完成
                NotificationController.broadcast("transcription_done", Map.of(
                        "audioId", audioId,
                        "status", 2
                ));
            }

        } catch (Exception e) {
            // 更新失败状态
            LambdaQueryWrapper<AudioTranscriptionMinutes> query = new LambdaQueryWrapper<>();
            query.eq(AudioTranscriptionMinutes::getAudioId, audioId)
                    .eq(AudioTranscriptionMinutes::getIsDeleted, false);
            AudioTranscriptionMinutes transcription = audioTranscriptionMapper.selectOne(query);

            if (transcription != null) {
                transcription.setTranscriptionStatus(-1);
                transcription.setTranscriptionError(e.getMessage());
                audioTranscriptionMapper.updateById(transcription);

                // 广播通知：任务失败
                NotificationController.broadcast("transcription_error", Map.of(
                        "audioId", audioId,
                        "msg", e.getMessage()
                ));
            }
        }
    }

    /**
     * 数据清洗：将原始 JSON 转换为前端所需格式
     */
    private Map<String, Object> cleanTranscriptionData(String rawJson) {
        Map<String, Object> result = new HashMap<>();
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode transcripts = root.get("transcripts");

            List<Map<String, Object>> formattedList = new ArrayList<>();
            Set<String> speakerSet = new TreeSet<>();

            if (transcripts != null && transcripts.isArray()) {
                for (JsonNode transcript : transcripts) {
                    JsonNode sentences = transcript.get("sentences");

                    if (sentences != null && sentences.isArray()) {
                        for (JsonNode sentence : sentences) {
                            Map<String, Object> item = new HashMap<>();

                            // 获取发言人 ID 并转换格式
                            int speakerId = sentence.get("speaker_id").asInt(0);
                            String speakerLabel = "speaker_" + (speakerId + 1);

                            item.put("speaker", speakerLabel);
                            item.put("begin_time", sentence.get("begin_time").asLong(0));
                            item.put("end_time", sentence.get("end_time").asLong(0));
                            item.put("text", sentence.get("text").asText());

                            formattedList.add(item);
                            speakerSet.add(speakerLabel);
                        }
                    }
                }
            }

            // 生成 speakers 字符串
            String speakersStr = String.join(",", speakerSet);

            // 将 List 转回 JSON 字符串
            result.put("formattedText", objectMapper.writeValueAsString(formattedList));
            result.put("speakers", speakersStr);

        } catch (Exception e) {
            log.error("转写数据清洗失败", e);
            result.put("formattedText", "[]");
            result.put("speakers", "");
        }
        return result;
    }
}
