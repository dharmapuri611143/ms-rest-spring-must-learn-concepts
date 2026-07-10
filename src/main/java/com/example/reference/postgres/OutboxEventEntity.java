package com.example.reference.postgres;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("outbox_events")
public class OutboxEventEntity {
    @Id
    private Long id;
    private String eventId;
    private String aggregateId;
    private String eventType;
    private String payload;
    private boolean published;
    private Instant createdAt;
    private Instant publishedAt;

    public static OutboxEventEntity create(String aggregateId, String eventType, String payload) {
        OutboxEventEntity e = new OutboxEventEntity();
        e.eventId = UUID.randomUUID().toString();
        e.aggregateId = aggregateId;
        e.eventType = eventType;
        e.payload = payload;
        e.published = false;
        e.createdAt = Instant.now();
        return e;
    }

    public OutboxEventEntity markPublished() {
        this.published = true;
        this.publishedAt = Instant.now();
        return this;
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getAggregateId() { return aggregateId; }
    public String getEventType() { return eventType; }
    public String getPayload() { return payload; }
    public boolean isPublished() { return published; }
}
