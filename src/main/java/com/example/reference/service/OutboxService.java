package com.example.reference.service;

import com.example.reference.postgres.OutboxEventEntity;
import com.example.reference.postgres.OutboxRepository;
import com.example.reference.postgres.PaymentEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class OutboxService {
    private final OutboxRepository outboxRepository;

    public OutboxService(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    public Mono<Void> storeEvent(PaymentEntity payment, String payload) {
        return outboxRepository.save(OutboxEventEntity.create(payment.getPaymentId(), "PaymentStatusChanged", payload)).then();
    }
}
