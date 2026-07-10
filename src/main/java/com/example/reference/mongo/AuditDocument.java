package com.example.reference.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document("payment_audit")
public record AuditDocument(
        @Id String id,
        String paymentId,
        String tenantId,
        String eventType,
        Map<String, Object> details,
        Instant createdAt
) {}
