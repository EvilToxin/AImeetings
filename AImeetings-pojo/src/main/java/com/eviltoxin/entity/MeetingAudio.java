package com.eviltoxin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("meeting_audio")
public class MeetingAudio implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long audioId;

    private Long meetingId;

    private String audioName;

    private BigDecimal audioSize;

    private String filePath;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime uploadTime;

    private Boolean isDeleted;
}
