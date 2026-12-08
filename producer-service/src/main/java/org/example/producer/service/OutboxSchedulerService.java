package org.example.producer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.producer.config.properties.OutboxProperties;
import org.example.producer.entity.OutboxMessage;
import org.example.producer.repository.OutboxRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxSchedulerService {

    private final OutboxRepository outboxRepository;
    private final OutboxProperties properties;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay:5000}")
    public void publishPending() {
        List<OutboxMessage> batch = outboxRepository.findPending(PageRequest.of(0, properties.batchSize()));
        if (batch.isEmpty()) {
            return;
        }

        List<CompletableFuture<SendResult<String, String>>> futures = new ArrayList<>(batch.size());
        for (OutboxMessage message : batch) {
            futures.add(kafkaTemplate.send(
                    message.getTopic(),
                    message.getMessageId().toString(),
                    message.getPayload()
            ));
        }

        List<Long> publishedIds = new ArrayList<>();
        for (int index = 0; index < batch.size(); index++) {
            OutboxMessage message = batch.get(index);
            try {
                SendResult<String, String> result = futures.get(index)
                        .get(properties.sendTimeoutMs(), TimeUnit.MILLISECONDS);
                publishedIds.add(message.getId());
                log.debug("Published outbox message {} to {}-{} at offset {}",
                        message.getMessageId(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                log.error("Interrupted while publishing outbox message {}", message.getId(), exception);
                break;
            } catch (ExecutionException | TimeoutException exception) {
                log.error("Failed to publish outbox message {} to topic {}",
                        message.getId(), message.getTopic(), exception);
            }
        }

        if (!publishedIds.isEmpty()) {
            int updated = outboxRepository.markPublished(publishedIds, OffsetDateTime.now(ZoneOffset.UTC));
            log.debug("Marked {} outbox messages as published", updated);
        }
    }
}
