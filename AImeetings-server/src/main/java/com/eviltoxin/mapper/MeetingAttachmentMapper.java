package com.eviltoxin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eviltoxin.entity.MeetingAttachment;
import com.eviltoxin.vo.MeetingAttachmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MeetingAttachmentMapper extends BaseMapper<MeetingAttachment> {

    /**
     * 批量插入附件
     */
    int insertBatch(@Param("list") List<MeetingAttachment> list);

    /**
     * 查询会议附件
     */
    List<MeetingAttachmentVO> queryAttachments(@Param("meetingId") Long meetingId,
                                               @Param("userId") Long userId);
}
