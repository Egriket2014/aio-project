package org.example.producer.event;

import java.time.Instant;
import java.util.UUID;

public record MessageEvent(
        UUID messageId,
        UUID requestId,
        int copyNumber,
        String text,
        Instant createdAt
) {
}
