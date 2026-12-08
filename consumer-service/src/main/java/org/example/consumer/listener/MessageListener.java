package org.example.consumer.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.example.consumer.service.MessageService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageListener {

    private final MessageService processor;

    @KafkaListener(topics = "${app.message.topic:messages-topic}")
    public void onMessage(ConsumerRecord<String, String> record) {
        log.info("Received message key={} partition={} offset={}",
                record.key(), record.partition(), record.offset());
        processor.process(record.value());
    }
}
