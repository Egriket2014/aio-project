package org.example.producer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.producer.dto.CreateMessageRequest;
import org.example.producer.dto.CreateMessageResponse;
import org.example.producer.config.properties.KafkaProperties;
import org.example.producer.entity.MessageRequest;
import org.example.producer.repository.MessageRequestRepository;
import org.example.producer.entity.OutboxMessage;
import org.example.producer.repository.OutboxRepository;
import org.example.producer.event.MessageEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRequestRepository messageRequestRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final KafkaProperties properties;

    @Transactional
    public CreateMessageResponse create(CreateMessageRequest request) {
        int copies = request.copies() != null ? request.copies() : properties.defaultCopies();
        String baseText = request.text().trim();
        UUID requestId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);

        MessageRequest messageRequest = MessageRequest.builder()
                .id(requestId)
                .text(baseText)
                .copies(copies)
                .createdAt(createdAt)
                .build();
        messageRequestRepository.save(messageRequest);

        List<UUID> messageIds = new ArrayList<>(copies);
        List<OutboxMessage> outboxMessages = new ArrayList<>(copies);

        for (int copyNumber = 1; copyNumber <= copies; copyNumber++) {
            UUID messageId = UUID.randomUUID();
            String copyText = baseText + " " + copyNumber;
            MessageEvent event = new MessageEvent(
                    messageId,
                    requestId,
                    copyNumber,
                    copyText,
                    createdAt.toInstant()
            );
            messageIds.add(messageId);
            OutboxMessage outboxMessage = OutboxMessage.builder()
                    .messageId(messageId)
                    .requestId(requestId)
                    .topic(properties.topic())
                    .payload(toJson(event))
                    .createdAt(createdAt)
                    .build();
            outboxMessages.add(outboxMessage);
        }

        outboxRepository.saveAll(outboxMessages);

        return new CreateMessageResponse(requestId, messageIds, copies);
    }

    private String toJson(MessageEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize message event", exception);
        }
    }
}
