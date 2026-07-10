package com.example.reference.postgres;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface OutboxRepository extends ReactiveCrudRepository<OutboxEventEntity, Long> {
    @Query("SELECT * FROM outbox_events WHERE published = false ORDER BY created_at ASC LIMIT :limit")
    Flux<OutboxEventEntity> findUnpublished(@Param("limit") int limit);
}
