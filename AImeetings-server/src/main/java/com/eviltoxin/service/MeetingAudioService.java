package com.eviltoxin.service;

import com.eviltoxin.vo.MeetingAttachmentVO;
import com.eviltoxin.vo.MeetingAudioVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MeetingAudioService {

    /**
     * 查询会议录音
     */
    MeetingAudioVO queryAudio(Long meetingId);

    /**
     * 查询会议附件
     */
    List<MeetingAttachmentVO> queryAttachments(Long meetingId);

    /**
     * 上传会议录音
     */
    MeetingAudioVO uploadAudio(Long meetingId, MultipartFile file);

    /**
     * 上传会议附件
     */
    List<MeetingAttachmentVO> uploadAttachments(Long meetingId, List<MultipartFile> files);
}
