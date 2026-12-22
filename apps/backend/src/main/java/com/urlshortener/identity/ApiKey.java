package com.urlshortener.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "api_keys")
public class ApiKey {
    @Id
    private UUID id;
    @Column(name = "key_prefix", nullable = false, length = 16)
    private String keyPrefix;
    @Column(name = "key_hash", nullable = false, unique = true, length = 64)
    private String keyHash;
    @Column(length = 120)
    private String label;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "last_used_at")
    private Instant lastUsedAt;
    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected ApiKey() {
    }

    public ApiKey(UUID id, String keyPrefix, String keyHash, String label, Instant createdAt) {
        this.id = id;
        this.keyPrefix = keyPrefix;
        this.keyHash = keyHash;
        this.label = label;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getKeyPrefix() { return keyPrefix; }
    public String getKeyHash() { return keyHash; }
    public String getLabel() { return label; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastUsedAt() { return lastUsedAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public boolean isRevoked() { return revokedAt != null; }
    public void setLastUsedAt(Instant t) { this.lastUsedAt = t; }
    public void revoke(Instant t) { this.revokedAt = t; }
}
