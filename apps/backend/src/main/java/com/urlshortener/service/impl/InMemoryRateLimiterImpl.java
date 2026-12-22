package com.urlshortener.service.impl;

import com.urlshortener.service.RateLimiter;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "false")
public class InMemoryRateLimiterImpl implements RateLimiter {
    private record Window(long minute, AtomicInteger count) {
    }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    public boolean tryAcquire(String bucket, int limitPerMinute) {
        long minute = Instant.now().getEpochSecond() / 60;
        Window w = windows.compute(bucket, (k, old) ->
                old == null || old.minute() != minute ? new Window(minute, new AtomicInteger()) : old);
        return w.count().incrementAndGet() <= limitPerMinute;
    }
}
