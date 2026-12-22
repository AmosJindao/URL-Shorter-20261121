package com.urlshortener.model;

import com.urlshortener.entity.ApiKey;

import java.time.Instant;
import java.util.UUID;

/** API response for the ApiKey entity. Never includes the key hash. */
public record ApiKeyResponse(
        UUID id,
        String keyPrefix,
        String label,
        Instant createdAt,
        Instant lastUsedAt,
        boolean revoked) {

    public static ApiKeyResponse from(ApiKey key) {
        return new ApiKeyResponse(key.getId(), key.getKeyPrefix(), key.getLabel(),
                key.getCreatedAt(), key.getLastUsedAt(), key.getRevokedAt() != null);
    }
}
