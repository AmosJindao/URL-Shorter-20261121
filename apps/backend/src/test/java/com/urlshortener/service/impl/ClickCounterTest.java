package com.urlshortener.service.impl;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class ClickCounterTest {
    @Test
    void incrementsToday() {
        var counter = new InMemoryClickCounterImpl();
        counter.increment("abc");
        counter.increment("abc");
        counter.increment("xyz");
        assertThat(counter.todayCount("abc")).isEqualTo(2);
        assertThat(counter.count("abc", LocalDate.now(ZoneOffset.UTC).minusDays(1))).isZero();
    }
}
