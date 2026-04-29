package com.eviltoxin.service;

import com.eviltoxin.dto.AudioMinutesDTO;
import com.eviltoxin.vo.AudioMinutesVO;

public interface AudioMinutesService {

    /**
     * 获取转写纪要
     */
    AudioMinutesVO getAudioMinutes(Long audioId);

    /**
     * 编辑转写纪要
     */
    void updateAudioMinutes(AudioMinutesDTO audioMinutesDTO);

    /**
     * 触发转写生成纪要
     */
    AudioMinutesVO triggerAudioMinutes(Long audioId);
}
