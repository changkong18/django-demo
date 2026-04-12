package com.example.djangodemojava.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nh.api")
public record NhApiProperties(
        String baseUrl,
        String clientKey,
        String clientSecret
) {
}
