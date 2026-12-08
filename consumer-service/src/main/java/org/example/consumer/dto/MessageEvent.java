package org.example.consumer.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MessageEvent(
        String text,
        Instant createdAt,
        UUID messageId,
        UUID requestId,
        Integer copyNumber
) {
}
