package com.urlshortener.service.impl;

import java.util.Objects;

import com.urlshortener.service.ClickCounter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** clicks:{code}:{yyyy-MM-dd}, 48h TTL. Design: docs/design/html/cache.html */
@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "true", matchIfMissing = true)
public class RedisClickCounterImpl implements ClickCounter {
    private static final Logger log = LoggerFactory.getLogger(RedisClickCounterImpl.class);

    private final StringRedisTemplate redis;

    public RedisClickCounterImpl(StringRedisTemplate redis) {
        this.redis = redis;
    }

    private String key(String code, LocalDate date) {
        return "clicks:" + code + ":" + date;
    }

    @Override
    public void increment(String code) {
        try {
            String key = key(code, LocalDate.now(ZoneOffset.UTC));
            Long value = redis.opsForValue().increment(Objects.requireNonNull(key));
            if (value != null && value == 1L) {
                redis.expire(Objects.requireNonNull(key), Objects.requireNonNull(Duration.ofHours(48)));
            }
        } catch (Exception e) {
            log.warn("click counter increment failed for {}: {}", code, e.getMessage());
        }
    }

    @Override
    public long todayCount(String code) {
        return count(code, LocalDate.now(ZoneOffset.UTC));
    }

    @Override
    public long count(String code, LocalDate date) {
        try {
            String value = redis.opsForValue().get(Objects.requireNonNull(key(code, date)));
            return value == null ? 0 : Long.parseLong(value);
        } catch (Exception e) {
            return 0;
        }
    }
}
