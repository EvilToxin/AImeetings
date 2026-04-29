package com.eviltoxin.dto;

import lombok.Data;

@Data
public class AudioTranscriptionDTO {

    private Long audioId;

    private String transcriptionContent;

    private String speakers;
}
