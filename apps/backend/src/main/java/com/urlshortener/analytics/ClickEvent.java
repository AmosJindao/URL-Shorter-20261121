package com.urlshortener.analytics;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** Append-only click event. Raw IPs are never stored (salted hash only). */
@Entity
@Table(name = "click_events")
public class ClickEvent {
    @Id
    private UUID id;
    @Column(name = "link_id", nullable = false)
    private UUID linkId;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
    @Column(name = "referrer_host", length = 255)
    private String referrerHost;
    @Column(name = "user_agent", length = 512)
    private String userAgent;
    @Column(name = "ip_hash", length = 64)
    private String ipHash;
    @Column(name = "is_bot", nullable = false)
    private boolean bot;

    protected ClickEvent() {
    }

    public ClickEvent(UUID id, UUID linkId, Instant occurredAt, String referrerHost,
                      String userAgent, String ipHash, boolean bot) {
        this.id = id;
        this.linkId = linkId;
        this.occurredAt = occurredAt;
        this.referrerHost = referrerHost;
        this.userAgent = userAgent;
        this.ipHash = ipHash;
        this.bot = bot;
    }

    public UUID getId() { return id; }
    public UUID getLinkId() { return linkId; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getReferrerHost() { return referrerHost; }
    public String getUserAgent() { return userAgent; }
    public String getIpHash() { return ipHash; }
    public boolean isBot() { return bot; }
}
