package org.example.producer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.message")
public record MessageProperties(int defaultCopies, String topic) {
}
