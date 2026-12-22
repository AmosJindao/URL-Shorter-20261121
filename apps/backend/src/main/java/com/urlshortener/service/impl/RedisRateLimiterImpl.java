package com.urlshortener.service.impl;

import java.util.Objects;

import com.urlshortener.service.RateLimiter;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Redis atomic fixed-window limiter: rl:{bucket}:{window}, TTL window+60s.
 * Failure is surfaced as Unavailable so callers can fail closed where designed.
 */
@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "true", matchIfMissing = true)
public class RedisRateLimiterImpl implements RateLimiter {
    private final StringRedisTemplate redis;

    public RedisRateLimiterImpl(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public boolean tryAcquire(String bucket, int limitPerMinute) {
        long window = Instant.now().getEpochSecond() / 60;
        String key = "rl:" + bucket + ":" + window;
        try {
            Long count = redis.opsForValue().increment(key);
            if (count != null && count == 1L) {
                redis.expire(key, Objects.requireNonNull(Duration.ofSeconds(120)));
            }
            return count != null && count <= limitPerMinute;
        } catch (Exception e) {
            throw new Unavailable("rate limiter unavailable", e);
        }
    }
}
