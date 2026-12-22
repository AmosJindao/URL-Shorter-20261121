package com.urlshortener.shared;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String baseUrl,
        boolean redisEnabled,
        String bootstrapApiKey,
        String clickIpSalt,
        RateLimit rateLimit) {
    public record RateLimit(int createPerMinute, int miss404PerMinute) {
    }

    public AppProperties {
        if (baseUrl == null || baseUrl.isBlank()) baseUrl = "http://localhost:8080";
        if (baseUrl.endsWith("/")) baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        if (clickIpSalt == null) clickIpSalt = "";
        if (rateLimit == null) rateLimit = new RateLimit(60, 30);
    }
}
