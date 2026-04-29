package com.eviltoxin.service;

import com.eviltoxin.dto.MeetingDTO;
import com.eviltoxin.dto.MeetingPageDTO;
import com.eviltoxin.result.PageResult;
import com.eviltoxin.vo.MeetingListVO;

public interface MeetingService {
    /**
     * 查询会议
     */
    PageResult<MeetingListVO> selectMeetings(MeetingPageDTO meetingPageDTO);

    /**
     * 添加会议
     */
    void createMeeting(MeetingDTO meetingDTO);

    /**
     * 编辑会议
     */
    void updateMeeting(MeetingDTO meetingDTO);

    /**
     * 删除会议
     */
    void deleteMeeting(Long meetingId);
}
