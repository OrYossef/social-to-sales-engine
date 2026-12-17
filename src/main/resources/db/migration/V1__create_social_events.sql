-- Every incoming comment or mention. Meta keeps no history of notifications, so the raw change is stored too.
CREATE TABLE social_events (
    id                BIGSERIAL PRIMARY KEY,
    external_event_id VARCHAR(128) NOT NULL,
    platform          VARCHAR(8)   NOT NULL CHECK (platform IN ('IG', 'FB')),
    source            VARCHAR(16)  NOT NULL CHECK (source IN ('WEBHOOK', 'POLLING')),
    post_id           VARCHAR(128),
    ad_id             VARCHAR(128),
    author_handle     VARCHAR(255),
    raw_text          TEXT,
    raw_payload       JSONB        NOT NULL,
    status            VARCHAR(16)  NOT NULL CHECK (status IN ('RECEIVED', 'PROCESSING', 'PROCESSED', 'FAILED')),
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- Second idempotency layer (the first is a Redis key with a TTL).
    CONSTRAINT uq_social_events_external_event_id UNIQUE (external_event_id)
);

CREATE INDEX idx_social_events_status ON social_events (status);
CREATE INDEX idx_social_events_created_at ON social_events (created_at);
