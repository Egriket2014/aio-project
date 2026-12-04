package org.example.producer.dto;

import java.util.List;
import java.util.UUID;

public record CreateMessageResponse(
        UUID requestId,
        List<UUID> messageIds,
        int copies
) { }
