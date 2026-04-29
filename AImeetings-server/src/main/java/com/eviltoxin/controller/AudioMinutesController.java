package com.eviltoxin.controller;

import com.eviltoxin.dto.AudioMinutesDTO;
import com.eviltoxin.result.Result;
import com.eviltoxin.service.AudioMinutesService;
import com.eviltoxin.vo.AudioMinutesVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/meeting/{audioId}")
@Tag(name = "转写纪要管理")
public class AudioMinutesController {

    @Autowired
    private AudioMinutesService audioMinutesService;

    /**
     * 获取转写纪要
     */
    @GetMapping("/minutes")
    @Operation(summary = "获取转写纪要")
    public Result<AudioMinutesVO> getAudioMinutes(@PathVariable Long audioId) {
        AudioMinutesVO audioMinutesVO = audioMinutesService.getAudioMinutes(audioId);
        return Result.success(audioMinutesVO);
    }

    /**
     * 编辑转写纪要
     */
    @PutMapping("/minutes")
    @Operation(summary = "编辑转写纪要")
    public Result<Void> updateAudioMinutes(@PathVariable Long audioId,
                                           @RequestBody AudioMinutesDTO audioMinutesDTO){
        audioMinutesDTO.setAudioId(audioId);
        audioMinutesService.updateAudioMinutes(audioMinutesDTO);
        return Result.success();
    }

    /**
     * 触发转写生成纪要
     */
    @PostMapping("/minutes/generate")
    @Operation(summary = "触发转写生成纪要")
    public Result<AudioMinutesVO> triggerAudioMinutes(@PathVariable Long audioId) {
        AudioMinutesVO result = audioMinutesService.triggerAudioMinutes(audioId);
        return Result.success(result);
    }
}
