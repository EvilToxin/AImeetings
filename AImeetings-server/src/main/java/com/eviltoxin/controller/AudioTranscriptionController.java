package com.eviltoxin.controller;

import com.eviltoxin.dto.AudioTranscriptionDTO;
import com.eviltoxin.result.Result;
import com.eviltoxin.service.AudioTranscriptionService;
import com.eviltoxin.vo.AudioTranscriptionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/meeting/{audioId}")
@Tag(name = "录音转写管理")
public class AudioTranscriptionController {

    @Autowired
    private AudioTranscriptionService audioTranscriptionService;

    /**
     * 获取录音转写
     */
    @GetMapping("/transcription")
    @Operation(summary = "获取录音转写")
    public Result<AudioTranscriptionVO> getAudioTranscription(@PathVariable Long audioId) {
        AudioTranscriptionVO audioTranscriptionVO = audioTranscriptionService.getAudioTranscription(audioId);
        return Result.success(audioTranscriptionVO);
    }

    /**
     * 编辑录音转写
     */
    @PutMapping("/transcription")
    @Operation(summary = "编辑录音转写")
    public Result<Void> updateAudioTranscription(@PathVariable Long audioId,
                                                 @RequestBody AudioTranscriptionDTO audioTranscriptionDTO){
        audioTranscriptionDTO.setAudioId(audioId);
        audioTranscriptionService.updateAudioTranscription(audioTranscriptionDTO);
        return Result.success();
    }

    /**
     * 触发录音转写
     */
    @PostMapping("/transcription")
    @Operation(summary = "触发开始录音转写")
    public Result<AudioTranscriptionVO> triggerAudioTranscription(@PathVariable Long audioId) {
        AudioTranscriptionVO audioTranscriptionVO = audioTranscriptionService.triggerAudioTranscription(audioId);
        return Result.success(audioTranscriptionVO);
    }
}
