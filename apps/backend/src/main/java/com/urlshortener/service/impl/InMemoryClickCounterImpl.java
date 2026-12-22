package com.urlshortener.service.impl;

import com.urlshortener.service.ClickCounter;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "false")
public class InMemoryClickCounterImpl implements ClickCounter {
    private final Map<String, AtomicLong> counts = new ConcurrentHashMap<>();

    private String key(String code, LocalDate date) {
        return code + ":" + date;
    }

    @Override
    public void increment(String code) {
        counts.computeIfAbsent(key(code, LocalDate.now(ZoneOffset.UTC)),
                k -> new AtomicLong()).incrementAndGet();
    }

    @Override
    public long todayCount(String code) {
        return count(code, LocalDate.now(ZoneOffset.UTC));
    }

    @Override
    public long count(String code, LocalDate date) {
        AtomicLong v = counts.get(key(code, date));
        return v == null ? 0 : v.get();
    }
}
