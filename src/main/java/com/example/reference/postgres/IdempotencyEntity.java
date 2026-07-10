package com.example.reference.postgres;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("idempotency_records")
public class IdempotencyEntity {
    @Id
    private Long id;
    private String tenantId;
    private String idempotencyKey;
    private String requestHash;
    private String status;
    private String responseBody;
    private Instant createdAt;
    private Instant updatedAt;

    public static IdempotencyEntity processing(String tenantId, String key, String requestHash) {
        IdempotencyEntity e = new IdempotencyEntity();
        e.tenantId = tenantId;
        e.idempotencyKey = key;
        e.requestHash = requestHash;
        e.status = "PROCESSING";
        e.createdAt = Instant.now();
        e.updatedAt = e.createdAt;
        return e;
    }

    public IdempotencyEntity complete(String responseBody) {
        this.status = "COMPLETED";
        this.responseBody = responseBody;
        this.updatedAt = Instant.now();
        return this;
    }

    public Long getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getRequestHash() { return requestHash; }
    public String getStatus() { return status; }
    public String getResponseBody() { return responseBody; }
}
