package com.example.reference.kafka;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PaymentEventConsumer {
    private final Set<String> processedPayloadHashes = ConcurrentHashMap.newKeySet();
    private final MeterRegistry meterRegistry;

    public PaymentEventConsumer(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @KafkaListener(topics = "payments.events", groupId = "reference-service")
    public void consume(String payload) {
        if (!processedPayloadHashes.add(Integer.toHexString(payload.hashCode()))) {
            meterRegistry.counter("kafka_duplicate_event_total").increment();
            return;
        }
        meterRegistry.counter("kafka_event_consumed_total").increment();
    }
}
