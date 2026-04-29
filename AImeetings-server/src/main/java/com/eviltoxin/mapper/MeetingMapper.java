package com.eviltoxin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eviltoxin.context.BaseContext;
import com.eviltoxin.dto.MeetingDTO;
import com.eviltoxin.entity.Meeting;
import com.eviltoxin.vo.MeetingListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MeetingMapper extends BaseMapper<Meeting> {

    /**
     * 查询会议
     */
    Page<MeetingListVO> selectMeetingPage(Page<MeetingListVO> page,
                                          @Param("meetingName") String meetingName,
                                          @Param("userId") Long userId);
}
