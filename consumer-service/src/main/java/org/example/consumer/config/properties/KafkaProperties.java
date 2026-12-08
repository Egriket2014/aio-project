package org.example.consumer.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app.message")
public record KafkaProperties(
        @DefaultValue("messages-topic") String topic,
        @DefaultValue(".DLQ") String dlqSuffix,
        @DefaultValue("error") String errorWord
) {
    public String dlqTopic() {
        return topic + dlqSuffix;
    }
}
