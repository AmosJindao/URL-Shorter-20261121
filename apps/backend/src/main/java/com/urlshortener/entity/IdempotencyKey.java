package com.urlshortener.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
public class IdempotencyKey {
    @Embeddable
    public static class Id implements Serializable {
        @Column(name = "owner_key_id")
        private UUID ownerKeyId;
        @Column(name = "idem_key", length = 200)
        private String idemKey;

        protected Id() {
        }

        public Id(UUID ownerKeyId, String idemKey) {
            this.ownerKeyId = ownerKeyId;
            this.idemKey = idemKey;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id other)) return false;
            return Objects.equals(ownerKeyId, other.ownerKeyId)
                    && Objects.equals(idemKey, other.idemKey);
        }

        @Override
        public int hashCode() {
            return Objects.hash(ownerKeyId, idemKey);
        }
    }

    @EmbeddedId
    private Id id;
    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;
    @Column(name = "link_id", nullable = false)
    private UUID linkId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected IdempotencyKey() {
    }

    public IdempotencyKey(UUID ownerKeyId, String idemKey, String requestHash, UUID linkId, Instant createdAt) {
        this.id = new Id(ownerKeyId, idemKey);
        this.requestHash = requestHash;
        this.linkId = linkId;
        this.createdAt = createdAt;
    }

    public Id getId() { return id; }
    public String getRequestHash() { return requestHash; }
    public UUID getLinkId() { return linkId; }
    public Instant getCreatedAt() { return createdAt; }
}
