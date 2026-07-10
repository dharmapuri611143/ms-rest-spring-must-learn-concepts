package com.example.reference.service;

import com.example.reference.mongo.AuditDocument;
import com.example.reference.mongo.AuditRepository;
import com.example.reference.postgres.PaymentEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

@Service
public class AuditService {
    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public Mono<Void> record(PaymentEntity payment, String eventType) {
        AuditDocument document = new AuditDocument(null, payment.getPaymentId(), payment.getTenantId(), eventType,
                Map.of("status", payment.getStatus().name(), "amount", payment.getAmount().toPlainString()), Instant.now());
        return auditRepository.save(document).then();
    }
}
