package com.example.principal.notification;

import io.micrometer.core.instrument.MeterRegistry;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {
    private final Set<String> processed = ConcurrentHashMap.newKeySet();
    private final MeterRegistry metrics;

    public PaymentEventConsumer(MeterRegistry metrics) {
        this.metrics = metrics;
    }

    @KafkaListener(topics = "payments.events", groupId = "notification-service")
    public void consume(PaymentEvent event) {
        if (!processed.add(event.eventId())) {
            metrics.counter("kafka_duplicate_event_total").increment();
            return;
        }
        metrics.counter("notification_sent_total", "eventType", event.eventType()).increment();
        System.out.println("Notification sent for paymentId=" + event.paymentId() + ", status=" + event.status());
    }
}
