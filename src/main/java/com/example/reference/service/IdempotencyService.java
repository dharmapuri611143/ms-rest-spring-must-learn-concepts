package com.example.reference.service;

import com.example.reference.model.PaymentResponse;
import com.example.reference.postgres.IdempotencyEntity;
import com.example.reference.postgres.IdempotencyRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class IdempotencyService {
    private final IdempotencyRepository repository;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;

    public IdempotencyService(IdempotencyRepository repository, ObjectMapper objectMapper, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.meterRegistry = meterRegistry;
    }

    public Mono<IdempotencyDecision> start(String tenantId, String key, String requestHash) {
        return repository.findByTenantIdAndIdempotencyKey(tenantId, key)
                .flatMap(existing -> decision(existing, requestHash))
                .switchIfEmpty(repository.save(IdempotencyEntity.processing(tenantId, key, requestHash))
                        .map(saved -> IdempotencyDecision.proceed()))
                .onErrorResume(DuplicateKeyException.class,
                        ex -> repository.findByTenantIdAndIdempotencyKey(tenantId, key).flatMap(existing -> decision(existing, requestHash)));
    }

    public Mono<Void> complete(String tenantId, String key, PaymentResponse response) {
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(response))
                .flatMap(json -> repository.findByTenantIdAndIdempotencyKey(tenantId, key)
                        .flatMap(existing -> repository.save(existing.complete(json))))
                .then();
    }

    private Mono<IdempotencyDecision> decision(IdempotencyEntity existing, String requestHash) {
        if (!existing.getRequestHash().equals(requestHash)) {
            return Mono.just(IdempotencyDecision.conflict("Same idempotency key used with different payload"));
        }
        if ("PROCESSING".equals(existing.getStatus())) {
            return Mono.just(IdempotencyDecision.processing());
        }
        meterRegistry.counter("idempotency_replay_total").increment();
        return Mono.fromCallable(() -> objectMapper.readValue(existing.getResponseBody(), PaymentResponse.class))
                .map(IdempotencyDecision::replay);
    }

    public enum DecisionType { PROCEED, PROCESSING, REPLAY, CONFLICT }
    public record IdempotencyDecision(DecisionType type, PaymentResponse response, String message) {
        static IdempotencyDecision proceed() { return new IdempotencyDecision(DecisionType.PROCEED, null, "Proceed"); }
        static IdempotencyDecision processing() { return new IdempotencyDecision(DecisionType.PROCESSING, null, "Processing"); }
        static IdempotencyDecision replay(PaymentResponse response) { return new IdempotencyDecision(DecisionType.REPLAY, response, "Replay"); }
        static IdempotencyDecision conflict(String message) { return new IdempotencyDecision(DecisionType.CONFLICT, null, message); }
    }
}
