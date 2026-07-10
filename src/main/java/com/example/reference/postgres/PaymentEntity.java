package com.example.reference.postgres;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Table("payments")
public class PaymentEntity {
    @Id
    private Long id;
    private String paymentId;
    private String tenantId;
    private String idempotencyKey;
    private String fromAccountId;
    private String toAccountId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String processorReference;
    private Instant createdAt;
    private Instant updatedAt;

    public static PaymentEntity initiated(String paymentId, String tenantId, String idempotencyKey, String from, String to, BigDecimal amount, String currency) {
        PaymentEntity p = new PaymentEntity();
        p.paymentId = paymentId;
        p.tenantId = tenantId;
        p.idempotencyKey = idempotencyKey;
        p.fromAccountId = from;
        p.toAccountId = to;
        p.amount = amount;
        p.currency = currency;
        p.status = PaymentStatus.INITIATED;
        p.createdAt = Instant.now();
        p.updatedAt = p.createdAt;
        return p;
    }

    public PaymentEntity complete(String processorReference) {
        this.status = PaymentStatus.COMPLETED;
        this.processorReference = processorReference;
        this.updatedAt = Instant.now();
        return this;
    }

    public PaymentEntity pendingReconciliation(String reason) {
        this.status = PaymentStatus.PENDING_RECONCILIATION;
        this.processorReference = reason;
        this.updatedAt = Instant.now();
        return this;
    }

    public Long getId() { return id; }
    public String getPaymentId() { return paymentId; }
    public String getTenantId() { return tenantId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getFromAccountId() { return fromAccountId; }
    public String getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public PaymentStatus getStatus() { return status; }
    public String getProcessorReference() { return processorReference; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
