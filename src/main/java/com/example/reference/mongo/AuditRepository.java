package com.example.reference.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface AuditRepository extends ReactiveMongoRepository<AuditDocument, String> {
    Flux<AuditDocument> findByPaymentIdOrderByCreatedAtDesc(String paymentId);
}
