--liquibase formatted sql

--changeset aio:001-create-messages
CREATE TABLE messages (
    id          BIGSERIAL PRIMARY KEY,
    message_id  UUID NOT NULL,
    request_id  UUID,
    copy_number INTEGER,
    text        TEXT NOT NULL,
    created_at  TIMESTAMPTZ,
    received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_messages_message_id UNIQUE (message_id)
);
--rollback DROP TABLE messages;
