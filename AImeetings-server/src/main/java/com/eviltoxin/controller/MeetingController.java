package com.eviltoxin.controller;

import com.eviltoxin.dto.MeetingDTO;
import com.eviltoxin.dto.MeetingPageDTO;
import com.eviltoxin.result.PageResult;
import com.eviltoxin.result.Result;
import com.eviltoxin.service.MeetingService;
import com.eviltoxin.vo.MeetingListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/meeting")
@Tag(name = "会议管理")
public class MeetingController {

    @Autowired
    private MeetingService meetingService;

    /**
     * 查询会议
     */
    @GetMapping
    @Operation(summary = "查询会议")
    public Result<PageResult<MeetingListVO>> selectMeetings(MeetingPageDTO meetingPageDTO) {
        PageResult<MeetingListVO> pageResult = meetingService.selectMeetings(meetingPageDTO);
        return Result.success(pageResult);
    }

    /**
     * 添加会议
     */
    @PostMapping
    @Operation(summary = "添加会议")
    public Result<Void> createMeeting(@RequestBody MeetingDTO meetingDTO) {
        meetingService.createMeeting(meetingDTO);
        return Result.success();
    }

    /**
     * 编辑会议
     */
    @PutMapping
    @Operation(summary = "编辑会议")
    public Result<Void> updateMeeting(@RequestBody MeetingDTO meetingDTO) {
        meetingService.updateMeeting(meetingDTO);
        return Result.success();
    }

    /**
     * 删除会议
     */
    @DeleteMapping
    @Operation(summary = "删除会议")
    public Result<Void> deleteMeeting(@RequestBody Long meetingId) {
        meetingService.deleteMeeting(meetingId);
        return Result.success();
    }
}
