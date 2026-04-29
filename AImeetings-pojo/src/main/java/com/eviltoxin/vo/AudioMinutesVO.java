package com.eviltoxin.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AudioMinutesVO {

    private String minutesContent;

    private Integer minutesStatus; // 0: 未生成, 1: 生成中, 2: 生成完成, -1: 生成失败
}
