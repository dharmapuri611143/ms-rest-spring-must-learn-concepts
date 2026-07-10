package com.example.reference.postgres;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface IdempotencyRepository extends ReactiveCrudRepository<IdempotencyEntity, Long> {
    Mono<IdempotencyEntity> findByTenantIdAndIdempotencyKey(String tenantId, String idempotencyKey);
}
