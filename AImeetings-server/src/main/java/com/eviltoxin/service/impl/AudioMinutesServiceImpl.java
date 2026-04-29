package com.eviltoxin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eviltoxin.constant.MessageConstant;
import com.eviltoxin.context.BaseContext;
import com.eviltoxin.controller.NotificationController;
import com.eviltoxin.dto.AudioMinutesDTO;
import com.eviltoxin.entity.AudioTranscriptionMinutes;
import com.eviltoxin.entity.MeetingAudio;
import com.eviltoxin.exception.MeetingErrorException;
import com.eviltoxin.mapper.AudioMinutesMapper;
import com.eviltoxin.mapper.MeetingAudioMapper;
import com.eviltoxin.mapper.MeetingMapper;
import com.eviltoxin.service.AudioMinutesService;
import com.eviltoxin.vo.AudioMinutesVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AudioMinutesServiceImpl implements AudioMinutesService {

    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private MeetingAudioMapper meetingAudioMapper;
    @Autowired
    private AudioMinutesMapper audioMinutesMapper;
    @Autowired
    RestTemplate restTemplate;
    @Value("${deepseek.api-key}")
    private String deepseekApiKey;

    /**
     * 获取转写纪要
     */
    public AudioMinutesVO getAudioMinutes(Long audioId){
        return audioMinutesMapper.getAudioMinutes(audioId, BaseContext.getCurrentId());
    }

    /**
     * 编辑转写纪要
     */
    public void updateAudioMinutes(AudioMinutesDTO audioMinutesDTO){
        try{
            audioMinutesMapper.updateAudioMinutes(audioMinutesDTO, BaseContext.getCurrentId());
        }catch (Exception e){
            throw new MeetingErrorException(MessageConstant.MINUTES_UPDATE_FAILED);
        }
    }

    /**
     * 触发转写生成纪要
     */
    public AudioMinutesVO triggerAudioMinutes(Long audioId){

        // 查询音频是否存在
        validateAudioExists(audioId);

        // 确保数据库里有这条记录
        ensureMinutesRecord(audioId);

        // 异步调用 AI 生成纪要
        asyncGenerateMinutes(audioId);

        // 立即返回空结果（状态为生成中）
        return AudioMinutesVO.builder()
                .minutesContent("")
                .minutesStatus(1)
                .build();
    }




    /**
     * 验证音频是否存在
     */
    private void validateAudioExists(Long audioId) {
        LambdaQueryWrapper<MeetingAudio> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MeetingAudio::getAudioId, audioId)
                .eq(MeetingAudio::getIsDeleted, false);
        MeetingAudio meetingAudio = meetingAudioMapper.selectOne(queryWrapper);

        if (meetingAudio == null) {
            throw new MeetingErrorException(MessageConstant.AUDIO_NOT_EXIST);
        }
    }

    /**
     * 确保纪要记录存在（独立事务，保证原子性）
     */
    @Transactional
    private void ensureMinutesRecord(Long audioId) {
        LambdaQueryWrapper<AudioTranscriptionMinutes> query = new LambdaQueryWrapper<>();
        query.eq(AudioTranscriptionMinutes::getAudioId, audioId)
                .eq(AudioTranscriptionMinutes::getIsDeleted, false);

        // 如果不存在则插入
        if (audioMinutesMapper.selectCount(query) == 0) {
            AudioTranscriptionMinutes minutes = AudioTranscriptionMinutes.builder()
                    .audioId(audioId)
                    .transcriptionStatus(2)
                    .minutesStatus(0)
                    .isDeleted(false)
                    .build();
            audioMinutesMapper.insert(minutes);
        }
    }

    /**
     * 异步执行纪要生成
     */
    @Async
    public void asyncGenerateMinutes(Long audioId) {
        try {
            // 查询纪要是否
            LambdaQueryWrapper<AudioTranscriptionMinutes> query = new LambdaQueryWrapper<>();
            query.eq(AudioTranscriptionMinutes::getAudioId, audioId)
                    .eq(AudioTranscriptionMinutes::getIsDeleted, false);
            AudioTranscriptionMinutes minutes = audioMinutesMapper.selectOne(query);

            if (minutes == null) {
                throw new MeetingErrorException(MessageConstant.TRANSCRIPTION_NOT_EXIST);
            }

            // 一进异步线程，立马把状态改成 1（生成中）
            minutes.setMinutesStatus(1);
            minutes.setMinutesLastTime(LocalDateTime.now());
            audioMinutesMapper.updateById(minutes);

            // 获取转写内容和发言人
            String transcription = minutes.getTranscriptionContent();
            if (transcription == null || transcription.isEmpty()) {
                throw new MeetingErrorException(MessageConstant.TRANSCRIPTION_IS_EMPTY);
            }
            String speakers = minutes.getSpeakers() != null ? minutes.getSpeakers() : "";

            // 通过 audioId 查询会议信息
            LambdaQueryWrapper<MeetingAudio> audioQuery = new LambdaQueryWrapper<>();
            audioQuery.eq(MeetingAudio::getAudioId, audioId)
                    .eq(MeetingAudio::getIsDeleted, false);
            MeetingAudio meetingAudio = meetingAudioMapper.selectOne(audioQuery);

            String meetingName = "";
            String meetingTopic = "";
            String remark = "";

            if (meetingAudio != null) {
                LambdaQueryWrapper<com.eviltoxin.entity.Meeting> meetingQuery = new LambdaQueryWrapper<>();
                meetingQuery.eq(com.eviltoxin.entity.Meeting::getMeetingId, meetingAudio.getMeetingId())
                        .eq(com.eviltoxin.entity.Meeting::getIsDeleted, false);
                com.eviltoxin.entity.Meeting meeting = meetingMapper.selectOne(meetingQuery);

                if (meeting != null) {
                    meetingName = meeting.getMeetingName() != null ? meeting.getMeetingName() : "";
                    meetingTopic = meeting.getMeetingTopic() != null ? meeting.getMeetingTopic() : "";
                    remark = meeting.getRemark() != null ? meeting.getRemark() : "";
                }
            }

            // 构建提示词
            String prompt = buildPrompt(transcription, meetingName, meetingTopic, remark, speakers);

            // 调用 DeepSeek API 生成纪要
            String minutesContent = callDeepSeekAPI(prompt);

            // 保存纪要内容
            minutes.setMinutesContent(minutesContent);
            minutes.setMinutesStatus(2);
            minutes.setMinutesLastTime(LocalDateTime.now());
            audioMinutesMapper.updateById(minutes);

            // 广播通知：任务完成
            NotificationController.broadcast("minutes_done", Map.of(
                    "audioId", audioId,
                    "status", 2
            ));
        } catch (Exception e) {
            log.error("会议纪要生成失败: audioId={}", audioId, e);

            // 更新失败状态
            LambdaQueryWrapper<AudioTranscriptionMinutes> query = new LambdaQueryWrapper<>();
            query.eq(AudioTranscriptionMinutes::getAudioId, audioId)
                    .eq(AudioTranscriptionMinutes::getIsDeleted, false);
            AudioTranscriptionMinutes minutes = audioMinutesMapper.selectOne(query);

            if (minutes != null) {
                minutes.setMinutesStatus(-1);
                minutes.setMinutesError(e.getMessage());
                minutes.setMinutesLastTime(LocalDateTime.now());
                audioMinutesMapper.updateById(minutes);

                // 广播通知：任务失败
                NotificationController.broadcast("minutes_error", Map.of(
                        "audioId", audioId,
                        "msg", e.getMessage()
                ));
            }
        }
    }

    /**
     * 获取转写内容
     */
    private String getTranscriptionContent(Long audioId) {
        LambdaQueryWrapper<AudioTranscriptionMinutes> query = new LambdaQueryWrapper<>();
        query.eq(AudioTranscriptionMinutes::getAudioId, audioId)
                .eq(AudioTranscriptionMinutes::getIsDeleted, false);

        AudioTranscriptionMinutes record = audioMinutesMapper.selectOne(query);
        if (record == null) {
            throw new MeetingErrorException(MessageConstant.TRANSCRIPTION_NOT_EXIST);
        }

        return record.getTranscriptionContent();
    }

    /**
     * 构建提示词
     */
    private String buildPrompt(String transcription, String meetingName, String meetingTopic, String remark, String speakers) {
        return String.format(
                "你是一位专业的会议秘书。请根据以下会议转写内容，生成一份专业的会议纪要。\n\n" +
                        "【会议名称】\n%s\n\n" +
                        "【会议主题】\n%s\n\n" +
                        "【会议备注】\n%s\n\n" +
                        "【发言人列表】\n%s\n\n" +
                        "【转写内容】\n%s\n\n" +
                        "【核心要求】\n" +
                        "1. 用 Markdown 格式输出，要求排版清晰、层次分明\n" +
                        "2. 根据实际会议内容灵活调整结构：\n" +
                        "   - 如果是决策型会议，重点突出决议和行动项\n" +
                        "   - 如果是讨论型会议，重点梳理各方观点和讨论脉络\n" +
                        "   - 如果是同步型会议，重点概括信息和下一步计划\n" +
                        "   - 如果是其他类型，请自行判断，总结整理得当即可\n" +
                        "3. 自动识别并提取关键要素，例如：结论、待办事项、责任人、时间节点、待决策问题等\n" +
                        "4. 纪要应简洁、专业、突出重点，不要逐字罗列对话\n" +
                        "5. 输出的 Markdown 转换为 PDF 后需保持美观（合理使用标题、列表、加粗等）\n\n" +
                        "请直接输出纯 Markdown 格式的会议纪要，不要有其他任何多余解释。",
                meetingName,
                meetingTopic,
                remark,
                speakers,
                transcription
        );
    }

    /**
     * 调用 DeepSeek API
     */
    private String callDeepSeekAPI(String prompt) {
        try {
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + deepseekApiKey);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");

            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            requestBody.put("messages", new Object[]{message});

            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 调用 API
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    "https://api.deepseek.com/v1/chat/completions",
                    entity,
                    Map.class
            );

            // 提取生成的内容
            if (response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                Map<String, Object> choices = (Map<String, Object>) ((List<?>) body.get("choices")).get(0);
                Map<String, String> choiceMessage = (Map<String, String>) choices.get("message");
                String content = choiceMessage.get("content");

                // 日志记录 Token 消耗
                if (body.containsKey("usage")) {
                    Map<String, Object> usage = (Map<String, Object>) body.get("usage");
                    log.info("Token 消耗 - 输入: {}, 输出: {}, 总计: {}",
                            usage.get("prompt_tokens"),
                            usage.get("completion_tokens"),
                            usage.get("total_tokens"));
                }

                return content;
            } else {
                throw new RuntimeException("API 返回结果为空");
            }

        } catch (Exception e) {
            log.error("调用 DeepSeek API 失败", e);
            throw new RuntimeException("调用 AI API 失败: " + e.getMessage(), e);
        }
    }

}
