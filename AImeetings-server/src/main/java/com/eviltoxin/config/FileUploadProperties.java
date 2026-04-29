package com.eviltoxin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadProperties {

    private Long audioMaxSize;
    private Long attachmentMaxSize;

    private String audioAllowedTypes;
    private String attachmentAllowedTypes;

    private Integer attachmentMaxCount;
}
