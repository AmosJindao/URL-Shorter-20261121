CREATE TABLE idempotency_keys (
    owner_key_id UUID         NOT NULL,
    idem_key     VARCHAR(200) NOT NULL,
    request_hash VARCHAR(64)  NOT NULL,
    link_id      UUID         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    PRIMARY KEY (owner_key_id, idem_key)
);
