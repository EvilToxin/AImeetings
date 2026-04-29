package com.eviltoxin.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class MeetingPageDTO implements Serializable {

    private String meetingName;

    private Integer currentPage;

    private Integer pageSize;
}
