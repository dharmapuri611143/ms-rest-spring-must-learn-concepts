package com.example.reference.kafka;

import com.example.reference.postgres.OutboxEventEntity;
import com.example.reference.postgres.OutboxRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisher {
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final MeterRegistry meterRegistry;

    public OutboxPublisher(OutboxRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate, MeterRegistry meterRegistry) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.meterRegistry = meterRegistry;
    }

    @Scheduled(fixedDelayString = "${outbox.publisher-delay-ms:5000}")
    public void publish() {
        outboxRepository.findUnpublished(50)
                .flatMap(this::publishOne)
                .doOnError(ex -> meterRegistry.counter("outbox_publish_error_total").increment())
                .subscribe();
    }

    private reactor.core.publisher.Mono<OutboxEventEntity> publishOne(OutboxEventEntity event) {
        return reactor.core.publisher.Mono.fromFuture(kafkaTemplate.send("payments.events", event.getAggregateId(), event.getPayload()))
                .then(outboxRepository.save(event.markPublished()))
                .doOnSuccess(saved -> meterRegistry.counter("outbox_published_total").increment());
    }
}
