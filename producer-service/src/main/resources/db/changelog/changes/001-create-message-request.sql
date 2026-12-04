--liquibase formatted sql

--changeset aio:001-create-message-request
CREATE TABLE message_request (
    id         UUID PRIMARY KEY,
    text       TEXT NOT NULL,
    copies     INTEGER NOT NULL CHECK (copies > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
--rollback DROP TABLE message_request;
