package com.eviltoxin.controller;

import com.eviltoxin.result.Result;
import com.eviltoxin.service.MeetingAudioService;
import com.eviltoxin.vo.MeetingAttachmentVO;
import com.eviltoxin.vo.MeetingAudioVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/meeting/{meetingId}")
@Tag(name = "会议录音管理")
public class MeetingAudioController {

    @Autowired
    private MeetingAudioService meetingAudioService;

    /**
     * 查询会议录音
     */
    @GetMapping("/audio")
    @Operation(summary = "查询会议录音")
    public Result<MeetingAudioVO> queryAudio(@PathVariable Long meetingId) {
        MeetingAudioVO meetingAudioVO = meetingAudioService.queryAudio(meetingId);
        return Result.success(meetingAudioVO);
    }

    /**
     * 查询会议附件
     */
    @GetMapping("/attachments")
    @Operation(summary = "查询会议附件")
    public Result<List<MeetingAttachmentVO>> queryAttachments(@PathVariable Long meetingId) {
        List<MeetingAttachmentVO> meetingAttachmentVO = meetingAudioService.queryAttachments(meetingId);
        return Result.success(meetingAttachmentVO);
    }

    /**
     * 上传会议录音
     */
    @PostMapping("/audio")
    @Operation(summary = "上传会议录音")
    public Result<MeetingAudioVO> uploadAudio(
            @PathVariable Long meetingId,
            @RequestParam("file") MultipartFile file) {
        MeetingAudioVO meetingAudioVO = meetingAudioService.uploadAudio(meetingId, file);
        return Result.success(meetingAudioVO);
    }

    /**
     * 上传会议附件
     */
    @PutMapping("/attachments")
    @Operation(summary = "上传会议附件")
    public Result<List<MeetingAttachmentVO>> uploadAttachments(
            @PathVariable Long meetingId,
            @RequestParam("files") List<MultipartFile> files) {
        List<MeetingAttachmentVO> meetingAttachmentVO = meetingAudioService.uploadAttachments(meetingId, files);
        return Result.success(meetingAttachmentVO);
    }
}
