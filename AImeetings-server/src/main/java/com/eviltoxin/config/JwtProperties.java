package com.eviltoxin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String adminSecret;
    private Long adminExpiration;

    private String userSecret;
    private Long userExpiration;

    private List<String> whiteList;
}
