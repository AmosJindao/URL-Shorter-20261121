-- Baseline: api_keys, links, code sequence. Design: docs/design/html/data-model.html
CREATE SEQUENCE link_code_seq START WITH 1;

CREATE TABLE api_keys (
    id           UUID PRIMARY KEY,
    key_prefix   VARCHAR(16)  NOT NULL,
    key_hash     VARCHAR(64)  NOT NULL UNIQUE,
    label        VARCHAR(120),
    created_at   TIMESTAMPTZ  NOT NULL,
    last_used_at TIMESTAMPTZ,
    revoked_at   TIMESTAMPTZ
);

CREATE TABLE links (
    id              UUID PRIMARY KEY,
    code            VARCHAR(32)   NOT NULL UNIQUE,
    destination_url VARCHAR(2048) NOT NULL,
    title           VARCHAR(200),
    owner_key_id    UUID          NOT NULL REFERENCES api_keys(id),
    is_custom_alias BOOLEAN       NOT NULL DEFAULT FALSE,
    disabled        BOOLEAN       NOT NULL DEFAULT FALSE,
    expires_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ   NOT NULL,
    updated_at      TIMESTAMPTZ   NOT NULL,
    deleted_at      TIMESTAMPTZ,
    version         BIGINT        NOT NULL DEFAULT 0
);

CREATE INDEX idx_links_owner_created ON links (owner_key_id, created_at DESC, id DESC)
    WHERE deleted_at IS NULL;
CREATE INDEX idx_links_expires ON links (expires_at)
    WHERE expires_at IS NOT NULL AND deleted_at IS NULL;
