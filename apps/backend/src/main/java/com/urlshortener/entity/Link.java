package com.urlshortener.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "links")
public class Link {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true, length = 32)
    private String code;
    @Column(name = "destination_url", nullable = false, length = 2048)
    private String destinationUrl;
    @Column(length = 200)
    private String title;
    @Column(name = "owner_key_id", nullable = false)
    private UUID ownerKeyId;
    @Column(name = "is_custom_alias", nullable = false)
    private boolean customAlias;
    @Column(nullable = false)
    private boolean disabled;
    @Column(name = "expires_at")
    private Instant expiresAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Column(name = "deleted_at")
    private Instant deletedAt;
    @Version
    private long version;

    protected Link() {
    }

    public Link(UUID id, String code, String destinationUrl, String title, UUID ownerKeyId,
                boolean customAlias, Instant expiresAt, Instant now) {
        this.id = id;
        this.code = code;
        this.destinationUrl = destinationUrl;
        this.title = title;
        this.ownerKeyId = ownerKeyId;
        this.customAlias = customAlias;
        this.expiresAt = expiresAt;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public enum Status { ACTIVE, DISABLED, EXPIRED, DELETED }

    public Status statusAt(Instant now) {
        if (deletedAt != null) return Status.DELETED;
        if (disabled) return Status.DISABLED;
        if (expiresAt != null && !expiresAt.isAfter(now)) return Status.EXPIRED;
        return Status.ACTIVE;
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getDestinationUrl() { return destinationUrl; }
    public String getTitle() { return title; }
    public UUID getOwnerKeyId() { return ownerKeyId; }
    public boolean isCustomAlias() { return customAlias; }
    public boolean isDisabled() { return disabled; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
    public long getVersion() { return version; }

    public void setDestinationUrl(String v) { this.destinationUrl = v; }
    public void setTitle(String v) { this.title = v; }
    public void setDisabled(boolean v) { this.disabled = v; }
    public void setExpiresAt(Instant v) { this.expiresAt = v; }
    public void setUpdatedAt(Instant v) { this.updatedAt = v; }
    public void setDeletedAt(Instant v) { this.deletedAt = v; }
}
