package com.urlshortener.service.impl;

import com.urlshortener.service.LinkCache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Fallback when Redis is disabled (local tests). Same TTL semantics as Redis impl. */
@Component
@ConditionalOnProperty(name = "app.redis-enabled", havingValue = "false")
public class InMemoryLinkCacheImpl implements LinkCache {
    private record Entry(CachedLink value, Instant expiresAt) {
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Map<String, Instant> misses = new ConcurrentHashMap<>();

    @Override
    public Optional<CachedLink> get(String code) {
        Entry e = entries.get(code);
        if (e == null) return Optional.empty();
        if (e.expiresAt().isBefore(Instant.now())) {
            entries.remove(code);
            return Optional.empty();
        }
        return Optional.of(e.value());
    }

    @Override
    public void put(String code, CachedLink value) {
        Instant ttl = Instant.now().plus(Duration.ofHours(24));
        if (value.expiresAt() != null && value.expiresAt().isBefore(ttl)) ttl = value.expiresAt();
        entries.put(code, new Entry(value, ttl));
        misses.remove(code);
    }

    @Override
    public boolean isMiss(String code) {
        Instant until = misses.get(code);
        return until != null && until.isAfter(Instant.now());
    }

    @Override
    public void putMiss(String code) {
        misses.put(code, Instant.now().plusSeconds(60));
    }

    @Override
    public void evict(String code) {
        entries.remove(code);
        misses.remove(code);
    }
}
