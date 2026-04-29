package com.eviltoxin.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eviltoxin.constant.MessageConstant;
import com.eviltoxin.context.BaseContext;
import com.eviltoxin.dto.MeetingDTO;
import com.eviltoxin.dto.MeetingPageDTO;
import com.eviltoxin.entity.Meeting;
import com.eviltoxin.exception.MeetingErrorException;
import com.eviltoxin.mapper.MeetingMapper;
import com.eviltoxin.result.PageResult;
import com.eviltoxin.service.MeetingService;
import com.eviltoxin.vo.MeetingListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MeetingServiceImpl implements MeetingService {

    @Autowired
    private MeetingMapper meetingMapper;

    /**
     * 查询会议
     */
    public PageResult<MeetingListVO> selectMeetings(MeetingPageDTO meetingPageDTO){

        // 分页模板
        Page<MeetingListVO> page = new Page<>(meetingPageDTO.getCurrentPage(), meetingPageDTO.getPageSize());

        Page<MeetingListVO> resultPage = meetingMapper.selectMeetingPage(page,meetingPageDTO.getMeetingName(), BaseContext.getCurrentId());

        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    /**
     * 添加会议
     */
    public void createMeeting(MeetingDTO meetingDTO){
        if (meetingDTO.getMeetingName() == null || meetingDTO.getMeetingName().trim().isEmpty()) {
            throw new MeetingErrorException(MessageConstant.MEETING_NAME_IS_EMPTY);
        }

        // 完善会议默认信息
        Long meetingId = System.nanoTime();
        Meeting meeting = Meeting.builder()
                .meetingId(meetingId)
                .userId(BaseContext.getCurrentId())
                .meetingName(meetingDTO.getMeetingName())
                .meetingTopic(meetingDTO.getMeetingTopic())
                .remark(meetingDTO.getRemark())
                .isDeleted(false)
                .build();

        meetingMapper.insert(meeting);
    }

    /**
     * 编辑会议
     */
    public void updateMeeting(MeetingDTO meetingDTO) {
        if (meetingDTO.getMeetingName() == null || meetingDTO.getMeetingName().trim().isEmpty()) {
            throw new MeetingErrorException(MessageConstant.MEETING_NAME_IS_EMPTY);
        }

        LambdaUpdateWrapper<Meeting> wrapper = new LambdaUpdateWrapper<>();

        wrapper.eq(Meeting::getMeetingId, meetingDTO.getMeetingId())
                .eq(Meeting::getUserId, BaseContext.getCurrentId())
                .set(Meeting::getMeetingName, meetingDTO.getMeetingName())
                .set(Meeting::getMeetingTopic, meetingDTO.getMeetingTopic())
                .set(Meeting::getRemark, meetingDTO.getRemark());

        int updated = meetingMapper.update(null, wrapper);
        if (updated == 0) {
            throw new MeetingErrorException(MessageConstant.MEETING_NOT_EXIST);
        }
    }

    /**
     * 删除会议
     */
    public void deleteMeeting(Long meetingId){
        LambdaUpdateWrapper<Meeting> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Meeting::getMeetingId, meetingId)
                .eq(Meeting::getUserId, BaseContext.getCurrentId())
                .set(Meeting::getIsDeleted, true);  // 逻辑删除标记

        int result = meetingMapper.update(null, wrapper);
        if (result == 0) {
            throw new MeetingErrorException(MessageConstant.MEETING_NOT_EXIST);
        }
    }
}
