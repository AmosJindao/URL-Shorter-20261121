package com.urlshortener.service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Cache-aside store for redirect lookups. Design: docs/design/html/cache.html */
public interface LinkCache {
    record CachedLink(UUID linkId, String destinationUrl, String status, Instant expiresAt) {
    }

    Optional<CachedLink> get(String code);

    void put(String code, CachedLink value);

    boolean isMiss(String code);

    void putMiss(String code);

    void evict(String code);
}
