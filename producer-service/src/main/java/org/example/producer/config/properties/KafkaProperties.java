package org.example.producer.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.message")
public record KafkaProperties(
        int defaultCopies,
        String topic
) { }
