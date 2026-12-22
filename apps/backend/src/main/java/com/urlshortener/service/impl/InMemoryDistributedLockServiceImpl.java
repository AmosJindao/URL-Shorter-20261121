package com.urlshortener.service.impl;

import com.urlshortener.service.DistributedLockService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Fallback when Redis is disabled (local tests). Same TTL/token semantics. */
@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "false")
public class InMemoryDistributedLockServiceImpl implements DistributedLockService {
    private record Entry(String token, Instant expiresAt) {
    }

    private final Map<String, Entry> locks = new ConcurrentHashMap<>();

    @Override
    public Optional<LockHandle> tryLock(String key, Duration ttl) {
        String token = UUID.randomUUID().toString();
        Instant now = Instant.now();
        Entry mine = new Entry(token, now.plus(ttl));
        Entry current = locks.compute(key, (k, existing) ->
                existing == null || existing.expiresAt().isBefore(now) ? mine : existing);
        if (current != mine) {
            return Optional.empty();
        }
        return Optional.of(() -> locks.computeIfPresent(key,
                (k, existing) -> existing.token().equals(token) ? null : existing));
    }
}
