-- Analytics: append-only click_events (monthly partitioned), daily aggregates.
-- Design: docs/design/html/data-model.html
CREATE TABLE click_events (
    id            UUID        NOT NULL,
    link_id       UUID        NOT NULL REFERENCES links(id),
    occurred_at   TIMESTAMPTZ NOT NULL,
    referrer_host VARCHAR(255),
    user_agent    VARCHAR(512),
    ip_hash       VARCHAR(64),
    is_bot        BOOLEAN     NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id, occurred_at)
) PARTITION BY RANGE (occurred_at);

-- Default partition catches rows outside explicitly created monthly partitions;
-- monthly partitions are created ahead by the aggregation/maintenance job.
CREATE TABLE click_events_default PARTITION OF click_events DEFAULT;

CREATE INDEX idx_click_events_link_time ON click_events (link_id, occurred_at);

CREATE TABLE link_daily_stats (
    link_id         UUID   NOT NULL REFERENCES links(id),
    stat_date       DATE   NOT NULL,
    clicks          BIGINT NOT NULL DEFAULT 0,
    unique_visitors BIGINT NOT NULL DEFAULT 0,
    top_referrers   TEXT,
    top_user_agents TEXT,
    PRIMARY KEY (link_id, stat_date)
);
