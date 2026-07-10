package com.example.reference.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record PaymentResponse(
        String paymentId,
        String tenantId,
        String fromAccountId,
        String toAccountId,
        BigDecimal amount,
        String currency,
        String status,
        String message,
        Instant createdAt,
        Map<String, Link> _links
) {}
