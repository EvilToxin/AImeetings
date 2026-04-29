package com.eviltoxin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eviltoxin.dto.AudioTranscriptionDTO;
import com.eviltoxin.entity.AudioTranscriptionMinutes;
import com.eviltoxin.vo.AudioTranscriptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AudioTranscriptionMapper extends BaseMapper<AudioTranscriptionMinutes> {

    /**
     * 获取录音转写
     */
    AudioTranscriptionVO getAudioTranscription(@Param("audioId") Long audioId,
                                               @Param("userId") Long userId);

    /**
     * 编辑录音转写
     */
    void updateAudioTranscription(@Param("dto") AudioTranscriptionDTO audioTranscriptionDTO,
                                  @Param("userId") Long userId);
}
