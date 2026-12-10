package org.example.consumer.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class RandomValueMetrics {

    private final Random random = new Random();

    public RandomValueMetrics(MeterRegistry registry) {
        Gauge.builder("consumer.random.value", random, r -> r.nextInt(101))
                .description("Random value in range 0..100 generated at scrape time")
                .register(registry);
    }
}
