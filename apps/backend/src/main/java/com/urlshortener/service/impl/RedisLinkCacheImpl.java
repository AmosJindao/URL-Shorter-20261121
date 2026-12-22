package com.urlshortener.service.impl;

import java.util.Objects;

import com.urlshortener.service.LinkCache;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Redis cache-aside: link:{code} 24h TTL capped at expiry, link:miss:{code} 60s,
 * +/-10% jitter. Redis failure degrades to a cache miss (DB fallback), never an error.
 * Design: docs/design/html/cache.html
 */
@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "true", matchIfMissing = true)
public class RedisLinkCacheImpl implements LinkCache {
    private static final Logger log = LoggerFactory.getLogger(RedisLinkCacheImpl.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;

    public RedisLinkCacheImpl(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    @Override
    public Optional<CachedLink> get(String code) {
        try {
            String json = redis.opsForValue().get("link:" + code);
            if (json == null) return Optional.empty();
            return Optional.of(mapper.readValue(json, CachedLink.class));
        } catch (Exception e) {
            log.warn("Redis get failed for code {}, falling back to DB: {}", code, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(String code, CachedLink value) {
        try {
            Duration ttl = Duration.ofHours(24);
            if (value.expiresAt() != null) {
                Duration untilExpiry = Duration.between(Instant.now(), value.expiresAt());
                if (untilExpiry.isNegative() || untilExpiry.isZero()) return;
                if (untilExpiry.compareTo(ttl) < 0) ttl = untilExpiry;
            }
            long jittered = (long) (ttl.toSeconds() * (0.9 + ThreadLocalRandom.current().nextDouble(0.2)));
            redis.opsForValue().set("link:" + code, Objects.requireNonNull(mapper.writeValueAsString(value)),
                    Objects.requireNonNull(Duration.ofSeconds(Math.max(1, jittered))));
            redis.delete("link:miss:" + code);
        } catch (Exception e) {
            log.warn("Redis put failed for code {}: {}", code, e.getMessage());
        }
    }

    @Override
    public boolean isMiss(String code) {
        try {
            return Boolean.TRUE.equals(redis.hasKey("link:miss:" + code));
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void putMiss(String code) {
        try {
            redis.opsForValue().set("link:miss:" + code, "1", Objects.requireNonNull(Duration.ofSeconds(60)));
        } catch (Exception e) {
            log.warn("Redis putMiss failed for code {}: {}", code, e.getMessage());
        }
    }

    @Override
    public void evict(String code) {
        try {
            redis.delete("link:" + code);
            redis.delete("link:miss:" + code);
        } catch (Exception e) {
            log.warn("Redis evict failed for code {}: {}", code, e.getMessage());
        }
    }
}
