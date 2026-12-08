package org.example.consumer.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MessageMetrics {

    private final Counter inserted;
    private final Counter duplicate;
    private final Counter failed;

    public MessageMetrics(MeterRegistry registry) {
        this.inserted = Counter.builder("consumer.messages.received")
                .tag("result", "inserted")
                .description("Messages received by the consumer")
                .register(registry);
        this.duplicate = Counter.builder("consumer.messages.received")
                .tag("result", "duplicate")
                .description("Messages received by the consumer")
                .register(registry);
        this.failed = Counter.builder("consumer.messages.received")
                .tag("result", "failed")
                .description("Messages received by the consumer")
                .register(registry);
    }

    public void inserted() {
        inserted.increment();
    }

    public void duplicate() {
        duplicate.increment();
    }

    public void failed() {
        failed.increment();
    }
}
