package com.urlshortener.service.impl;

import com.urlshortener.service.DistributedLockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Redis distributed lock: SET key token NX PX ttl to acquire; a Lua script
 * deletes the key only if the token still matches, so a holder whose lock
 * expired can never release someone else's lock.
 */
@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "true", matchIfMissing = true)
public class RedisDistributedLockServiceImpl implements DistributedLockService {
    private static final Logger log = LoggerFactory.getLogger(RedisDistributedLockServiceImpl.class);
    private static final DefaultRedisScript<Long> UNLOCK = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    private final StringRedisTemplate redis;

    public RedisDistributedLockServiceImpl(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Optional<LockHandle> tryLock(String key, Duration ttl) {
        String token = UUID.randomUUID().toString();
        try {
            Boolean acquired = redis.opsForValue()
                    .setIfAbsent(Objects.requireNonNull(key), token, Objects.requireNonNull(ttl));
            if (!Boolean.TRUE.equals(acquired)) {
                return Optional.empty();
            }
        } catch (Exception e) {
            // Redis down: report "not acquired"; caller waits briefly then
            // falls back to the database (availability over stampede risk).
            log.warn("distributed lock acquire failed for {}: {}", key, e.getMessage());
            return Optional.empty();
        }
        return Optional.of(() -> {
            try {
                redis.execute(UNLOCK, List.of(Objects.requireNonNull(key)), token);
            } catch (Exception e) {
                log.warn("distributed lock release failed for {}: {}", key, e.getMessage());
            }
        });
    }
}
