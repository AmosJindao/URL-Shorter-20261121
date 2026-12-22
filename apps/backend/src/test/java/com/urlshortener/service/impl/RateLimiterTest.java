package com.urlshortener.service.impl;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimiterTest {
    @Test
    void fixedWindowLimit() {
        var limiter = new InMemoryRateLimiterImpl();
        assertThat(limiter.tryAcquire("b1", 2)).isTrue();
        assertThat(limiter.tryAcquire("b1", 2)).isTrue();
        assertThat(limiter.tryAcquire("b1", 2)).isFalse();
        assertThat(limiter.tryAcquire("b2", 2)).isTrue();
    }
}
