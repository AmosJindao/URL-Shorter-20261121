package com.urlshortener.service;

import com.urlshortener.entity.ApiKey;

import java.util.Optional;
import java.util.UUID;

public interface ApiKeyService {
    ApiKey createIfAbsent(String rawKey, String label);

    Optional<UUID> authenticate(String rawKey);

    void revoke(UUID keyId);
}
