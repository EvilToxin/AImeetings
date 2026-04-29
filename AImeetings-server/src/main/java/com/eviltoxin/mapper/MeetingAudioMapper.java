package com.eviltoxin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eviltoxin.entity.MeetingAudio;
import com.eviltoxin.vo.MeetingAudioVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MeetingAudioMapper extends BaseMapper<MeetingAudio> {

    /**
     * 查询会议录音
     */
    MeetingAudioVO queryAudio(@Param("meetingId") Long meetingId,
                              @Param("userId") Long userId);
}

