package com.eviltoxin.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AudioTranscriptionVO {

    private String transcriptionContent;

    private String speakers;

    private Integer transcriptionStatus; // 0: 未开始, 1: 转写中, 2: 转写完成, -1: 转写失败
}
