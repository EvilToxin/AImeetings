package com.eviltoxin.service;

import com.eviltoxin.dto.AudioTranscriptionDTO;
import com.eviltoxin.vo.AudioTranscriptionVO;

public interface AudioTranscriptionService {

    /**
     * 获取录音转写
     */
    AudioTranscriptionVO getAudioTranscription(Long audioId);

    /**
     * 编辑录音转写
     */
    void updateAudioTranscription(AudioTranscriptionDTO audioTranscriptionDTO);

    /**
     * 触发录音转写
     */
    AudioTranscriptionVO triggerAudioTranscription(Long audioId);
}
