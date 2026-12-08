package org.example.consumer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.consumer.config.properties.KafkaProperties;
import org.example.consumer.dto.MessageEvent;
import org.example.consumer.entity.Message;
import org.example.consumer.exception.MessageProcessingException;
import org.example.consumer.metrics.MessageMetrics;
import org.example.consumer.repository.MessageRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.regex.Pattern;

@Slf4j
@Service
public class MessageService {

    private final ObjectMapper objectMapper;
    private final MessageRepository messageRepository;
    private final MessageMetrics metrics;
    private final Pattern errorWord;

    public MessageService(ObjectMapper objectMapper,
                          MessageRepository messageRepository,
                          MessageMetrics metrics,
                          KafkaProperties properties) {
        this.objectMapper = objectMapper;
        this.messageRepository = messageRepository;
        this.metrics = metrics;
        this.errorWord = Pattern.compile("\\b" + Pattern.quote(properties.errorWord()) + "\\b",
                Pattern.CASE_INSENSITIVE);
    }

    public void process(String payload) {
        MessageEvent event = parse(payload);
        validate(event);
        if (errorWord.matcher(event.text()).find()) {
            metrics.failed();
            throw new MessageProcessingException("Simulated processing error for message " + event.messageId());
        }

        Message message = Message.builder()
                .messageId(event.messageId())
                .requestId(event.requestId())
                .copyNumber(event.copyNumber())
                .text(event.text())
                .createdAt(toOffsetDateTime(event.createdAt()))
                .receivedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();

        try {
            messageRepository.saveAndFlush(message);
            metrics.inserted();
            log.info("Stored message {} (request {}, copy {})",
                    event.messageId(), event.requestId(), event.copyNumber());
        } catch (DataIntegrityViolationException exception) {
            if (!isUniqueViolation(exception)) {
                throw exception;
            }
            metrics.duplicate();
            log.info("Duplicate message skipped: {}", event.messageId());
        }
    }

    private MessageEvent parse(String payload) {
        try {
            return objectMapper.readValue(payload, MessageEvent.class);
        } catch (JsonProcessingException e) {
            metrics.failed();
            throw new IllegalArgumentException("Malformed message payload", e);
        }
    }

    private void validate(MessageEvent event) {
        if (event.messageId() == null) {
            metrics.failed();
            throw new IllegalArgumentException("messageId is required");
        }
        if (event.text() == null || event.text().isBlank()) {
            metrics.failed();
            throw new IllegalArgumentException("text is required");
        }
    }

    private static OffsetDateTime toOffsetDateTime(Instant instant) {
        return instant == null ? null : OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    private static boolean isUniqueViolation(DataIntegrityViolationException exception) {
        Throwable cause = exception.getMostSpecificCause();
        return cause instanceof SQLException sqlException
                && "23505".equals(sqlException.getSQLState());
    }
}
