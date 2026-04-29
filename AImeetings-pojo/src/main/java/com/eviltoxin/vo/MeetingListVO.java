package com.eviltoxin.vo;


import io.swagger.v3.oas.annotations.media.Schema;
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
public class MeetingListVO implements Serializable {

    // 列表显示
    private String meetingName;

    private String audioName;

    private Integer attachmentCount;

    private Integer transcriptionStatus;

    private Integer minutesStatus;

    private LocalDateTime createTime;


    //弹窗显示
    private String meetingTopic;

    private String remark;

    //id
    private Long meetingId;

    private Long audioId;
}
