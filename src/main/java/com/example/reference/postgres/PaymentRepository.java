package com.example.reference.postgres;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PaymentRepository extends ReactiveCrudRepository<PaymentEntity, Long> {
    Mono<PaymentEntity> findByPaymentId(String paymentId);

    @Query("SELECT * FROM payments WHERE tenant_id = :tenantId ORDER BY created_at DESC LIMIT :size OFFSET :offset")
    Flux<PaymentEntity> findPage(@Param("tenantId") String tenantId, @Param("size") int size, @Param("offset") long offset);

    @Query("SELECT COUNT(*) FROM payments WHERE tenant_id = :tenantId")
    Mono<Long> countByTenant(@Param("tenantId") String tenantId);
}
