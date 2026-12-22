CREATE TABLE idempotency_keys (
    owner_key_id UUID         NOT NULL REFERENCES api_keys(id),
    idem_key     VARCHAR(200) NOT NULL,
    request_hash VARCHAR(64)  NOT NULL,
    link_id      UUID         NOT NULL REFERENCES links(id),
    created_at   TIMESTAMPTZ  NOT NULL,
    PRIMARY KEY (owner_key_id, idem_key)
);
