package com.example.principal.notification;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(String eventId, String eventType, String paymentId, String tenantId, String status,
                           BigDecimal amount, String currency, Instant occurredAt, int schemaVersion) {
}