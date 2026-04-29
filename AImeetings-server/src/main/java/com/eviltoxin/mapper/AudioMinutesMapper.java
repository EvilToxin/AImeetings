package com.eviltoxin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eviltoxin.dto.AudioMinutesDTO;
import com.eviltoxin.entity.AudioTranscriptionMinutes;
import com.eviltoxin.vo.AudioMinutesVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AudioMinutesMapper extends BaseMapper<AudioTranscriptionMinutes> {

    /**
     * 获取转写纪要
     */
    AudioMinutesVO getAudioMinutes(@Param("audioId") Long audioId,
                                   @Param("userId") Long userId);

    /**
     * 编辑转写纪要
     */
    void updateAudioMinutes(@Param("dto") AudioMinutesDTO audioMinutesDTO,
                            @Param("userId") Long userId);
}
