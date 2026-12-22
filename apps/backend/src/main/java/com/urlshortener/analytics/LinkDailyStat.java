package com.urlshortener.analytics;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "link_daily_stats")
public class LinkDailyStat {
    @Embeddable
    public static class Id implements Serializable {
        @Column(name = "link_id")
        private UUID linkId;
        @Column(name = "stat_date")
        private LocalDate statDate;

        protected Id() {
        }

        public Id(UUID linkId, LocalDate statDate) {
            this.linkId = linkId;
            this.statDate = statDate;
        }

        public UUID getLinkId() { return linkId; }
        public LocalDate getStatDate() { return statDate; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id other)) return false;
            return Objects.equals(linkId, other.linkId) && Objects.equals(statDate, other.statDate);
        }

        @Override
        public int hashCode() {
            return Objects.hash(linkId, statDate);
        }
    }

    @EmbeddedId
    private Id id;
    @Column(nullable = false)
    private long clicks;
    @Column(name = "unique_visitors", nullable = false)
    private long uniqueVisitors;
    @Column(name = "top_referrers", columnDefinition = "TEXT")
    private String topReferrers;
    @Column(name = "top_user_agents", columnDefinition = "TEXT")
    private String topUserAgents;

    protected LinkDailyStat() {
    }

    public LinkDailyStat(UUID linkId, LocalDate statDate, long clicks, long uniqueVisitors,
                         String topReferrers, String topUserAgents) {
        this.id = new Id(linkId, statDate);
        this.clicks = clicks;
        this.uniqueVisitors = uniqueVisitors;
        this.topReferrers = topReferrers;
        this.topUserAgents = topUserAgents;
    }

    public Id getId() { return id; }
    public long getClicks() { return clicks; }
    public long getUniqueVisitors() { return uniqueVisitors; }
    public String getTopReferrers() { return topReferrers; }
    public String getTopUserAgents() { return topUserAgents; }
}
