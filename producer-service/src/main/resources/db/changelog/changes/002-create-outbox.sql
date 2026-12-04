--liquibase formatted sql

--changeset aio:002-create-outbox
CREATE TABLE outbox (
    id           BIGSERIAL PRIMARY KEY,
    message_id   UUID NOT NULL UNIQUE,
    request_id   UUID NOT NULL REFERENCES message_request (id),
    topic        VARCHAR(255) NOT NULL,
    payload      JSONB NOT NULL,
    published    BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);

CREATE INDEX idx_outbox_pending ON outbox (id) WHERE published = FALSE;
--rollback DROP TABLE outbox;
