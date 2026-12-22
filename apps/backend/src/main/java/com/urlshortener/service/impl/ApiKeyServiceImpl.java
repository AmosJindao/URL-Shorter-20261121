package com.urlshortener.service.impl;

import java.util.Objects;

import com.urlshortener.service.*;

import com.urlshortener.repository.ApiKeyRepository;
import com.urlshortener.entity.ApiKey;

import com.urlshortener.config.AppProperties;
import com.urlshortener.shared.Hashing;
import com.urlshortener.shared.UuidV7;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * API keys are stored only as SHA-256 hashes. Auth lookups are cached for 60s,
 * which bounds revocation lag (design: docs/design/html/cache.html).
 */
@Service
public class ApiKeyServiceImpl implements ApiKeyService, ApplicationRunner {
    private static final Duration AUTH_CACHE_TTL = Duration.ofSeconds(60);

    private final ApiKeyRepository repository;
    private final AppProperties properties;
    private final Map<String, CachedAuth> cache = new ConcurrentHashMap<>();

    private record CachedAuth(UUID keyId, Instant expiresAt) {
    }

    public ApiKeyServiceImpl(ApiKeyRepository repository, AppProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String bootstrap = properties.bootstrapApiKey();
        if (bootstrap != null && !bootstrap.isBlank()) {
            createIfAbsent(bootstrap, "bootstrap");
        }
    }

    @Transactional
    public ApiKey createIfAbsent(String rawKey, String label) {
        String hash = Hashing.sha256Hex(rawKey);
        return repository.findByKeyHash(hash).orElseGet(() -> repository.save(new ApiKey(
                UuidV7.generate(),
                rawKey.substring(0, Math.min(8, rawKey.length())),
                hash, label, Instant.now())));
    }

    @Transactional
    public Optional<UUID> authenticate(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) return Optional.empty();
        String hash = Hashing.sha256Hex(rawKey);
        CachedAuth cached = cache.get(hash);
        if (cached != null && cached.expiresAt().isAfter(Instant.now())) {
            return Optional.of(cached.keyId());
        }
        Optional<ApiKey> found = repository.findByKeyHash(hash);
        if (found.isEmpty() || found.get().isRevoked()) {
            cache.remove(hash);
            return Optional.empty();
        }
        ApiKey key = found.get();
        key.setLastUsedAt(Instant.now());
        repository.save(key);
        cache.put(hash, new CachedAuth(key.getId(), Instant.now().plus(AUTH_CACHE_TTL)));
        return Optional.of(key.getId());
    }

    @Transactional
    public void revoke(UUID keyId) {
        repository.findById(Objects.requireNonNull(keyId)).ifPresent(k -> {
            k.revoke(Instant.now());
            repository.save(k);
            cache.remove(k.getKeyHash());
        });
    }
}
