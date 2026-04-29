package com.eviltoxin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("ai_invoke_log")
public class AiInvokeLog implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long audioId;
    private Integer apiType;
    private String requestParams;
    private String responseData;
    private Integer tokenUsage;
    private Integer invokeStatus;
    private String errorMessage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMs;
    private Boolean isDeleted;
}
