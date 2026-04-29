package com.eviltoxin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("audio_transcription_minutes")
public class AudioTranscriptionMinutes implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long audioId;

    private String transcriptionContent;

    private String speakers;

    private String minutesContent;

    private Integer transcriptionStatus; // 0: 未开始, 1: 转写中, 2: 转写完成, -1: 转写失败

    private Integer minutesStatus; // 0: 未生成, 1: 生成中, 2: 生成完成, -1: 生成失败

    private String transcriptionError;

    private String minutesError;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime transcriptionLastTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime minutesLastTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;
}
