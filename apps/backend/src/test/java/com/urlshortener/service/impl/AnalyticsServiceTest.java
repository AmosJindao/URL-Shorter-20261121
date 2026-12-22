package com.urlshortener.service.impl;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsServiceTest {
    @Test
    void botDetection() {
        assertThat(AnalyticsServiceImpl.isBot("Googlebot/2.1")).isTrue();
        assertThat(AnalyticsServiceImpl.isBot("curl/8.5.0")).isTrue();
        assertThat(AnalyticsServiceImpl.isBot("Mozilla/5.0 (iPhone) Safari")).isFalse();
        assertThat(AnalyticsServiceImpl.isBot(null)).isFalse();
    }

    @Test
    void referrerHostOnly() {
        assertThat(AnalyticsServiceImpl.referrerHost("https://News.Example.com/story?id=1"))
                .isEqualTo("news.example.com");
        assertThat(AnalyticsServiceImpl.referrerHost(null)).isNull();
        assertThat(AnalyticsServiceImpl.referrerHost("not a url")).isNull();
    }
}
