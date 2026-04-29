package com.eviltoxin.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class MeetingDTO implements Serializable {

    private Long meetingId;

    private String meetingName;

    private String meetingTopic;

    private String remark;
}
