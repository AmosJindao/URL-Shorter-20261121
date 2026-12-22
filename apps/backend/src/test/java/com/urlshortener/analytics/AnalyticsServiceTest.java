package com.urlshortener.analytics;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsServiceTest {
    @Test
    void botDetection() {
        assertThat(AnalyticsService.isBot("Googlebot/2.1")).isTrue();
        assertThat(AnalyticsService.isBot("curl/8.5.0")).isTrue();
        assertThat(AnalyticsService.isBot("Mozilla/5.0 (iPhone) Safari")).isFalse();
        assertThat(AnalyticsService.isBot(null)).isFalse();
    }

    @Test
    void referrerHostOnly() {
        assertThat(AnalyticsService.referrerHost("https://News.Example.com/story?id=1"))
                .isEqualTo("news.example.com");
        assertThat(AnalyticsService.referrerHost(null)).isNull();
        assertThat(AnalyticsService.referrerHost("not a url")).isNull();
    }
}
