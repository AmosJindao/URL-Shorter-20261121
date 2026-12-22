package com.urlshortener.model;

import com.urlshortener.entity.IdempotencyKey;

import java.time.Instant;
import java.util.UUID;

/** API response for the IdempotencyKey entity. Never includes the request hash. */
public record IdempotencyKeyResponse(
        UUID linkId,
        Instant createdAt) {

    public static IdempotencyKeyResponse from(IdempotencyKey key) {
        return new IdempotencyKeyResponse(key.getLinkId(), key.getCreatedAt());
    }
}
