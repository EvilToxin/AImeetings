package com.eviltoxin.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingAudioVO {

    private Long audioId;

    private String audioName;

    private BigDecimal audioSize;

    private LocalDateTime uploadTime;
}
