package com.example.reference.service;

import com.example.reference.model.*;
import com.example.reference.postgres.*;
import com.example.reference.support.BusinessException;
import com.example.reference.support.HashingSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final IdempotencyService idempotencyService;
    private final ProcessorClient processorClient;
    private final AuditService auditService;
    private final OutboxService outboxService;
    private final ReactiveStringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final TransactionalOperator tx;
    private final MeterRegistry meterRegistry;

    public PaymentService(PaymentRepository paymentRepository,
                          IdempotencyService idempotencyService,
                          ProcessorClient processorClient,
                          AuditService auditService,
                          OutboxService outboxService,
                          ReactiveStringRedisTemplate redis,
                          ObjectMapper objectMapper,
                          TransactionalOperator tx,
                          MeterRegistry meterRegistry) {
        this.paymentRepository = paymentRepository;
        this.idempotencyService = idempotencyService;
        this.processorClient = processorClient;
        this.auditService = auditService;
        this.outboxService = outboxService;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.tx = tx;
        this.meterRegistry = meterRegistry;
    }

    public Mono<PaymentResponse> createPayment(String tenantId, String idempotencyKey, PaymentCreateRequest request) {
        validate(request);
        String requestHash = HashingSupport.sha256(request.toString());

        return idempotencyService.start(tenantId, idempotencyKey, requestHash)
                .flatMap(decision -> switch (decision.type()) {
                    case PROCEED -> processNewPayment(tenantId, idempotencyKey, request);
                    case PROCESSING -> Mono.error(new BusinessException(HttpStatus.ACCEPTED, "PAYMENT_PROCESSING", "Payment is already processing"));
                    case REPLAY -> Mono.just(decision.response());
                    case CONFLICT -> Mono.error(new BusinessException(HttpStatus.CONFLICT, "IDEMPOTENCY_CONFLICT", decision.message()));
                });
    }

    private Mono<PaymentResponse> processNewPayment(String tenantId, String idempotencyKey, PaymentCreateRequest request) {
        String paymentId = UUID.randomUUID().toString();
        PaymentEntity entity = PaymentEntity.initiated(paymentId, tenantId, idempotencyKey,
                request.fromAccountId(), request.toAccountId(), request.amount(), request.currency());

        Mono<PaymentEntity> workflow = paymentRepository.save(entity)
                .flatMap(saved -> processorClient.submit(toProcessorRequest(saved))
                        .map(processorResponse -> {
                            if ("ACCEPTED".equalsIgnoreCase(processorResponse.status())) {
                                meterRegistry.counter("payment_success_total").increment();
                                return saved.complete(processorResponse.processorReference());
                            }
                            meterRegistry.counter("payment_pending_reconciliation_total").increment();
                            return saved.pendingReconciliation(processorResponse.message());
                        })
                        .flatMap(paymentRepository::save)
                        .flatMap(updated -> toJson(toResponse(updated, "Payment processed"))
                                .flatMap(json -> outboxService.storeEvent(updated, json).thenReturn(updated))));

        return tx.transactional(workflow)
                .flatMap(updated -> {
                    PaymentResponse response = toResponse(updated, "Payment accepted");
                    return auditService.record(updated, "PAYMENT_CREATED")
                            .then(idempotencyService.complete(tenantId, idempotencyKey, response))
                            .then(cache(response))
                            .thenReturn(response);
                });
    }

    public Mono<PaymentResponse> getPayment(String paymentId) {
        String key = "payment:" + paymentId;
        return redis.opsForValue().get(key)
                .flatMap(json -> fromJson(json, PaymentResponse.class))
                .switchIfEmpty(paymentRepository.findByPaymentId(paymentId)
                        .switchIfEmpty(Mono.error(new BusinessException(HttpStatus.NOT_FOUND, "PAYMENT_NOT_FOUND", "Payment not found")))
                        .map(entity -> toResponse(entity, "Payment fetched"))
                        .flatMap(this::cache));
    }

    public Mono<PageResponse<PaymentResponse>> listPayments(String tenantId, int page, int size) {
        long offset = (long) page * size;
        Mono<java.util.List<PaymentResponse>> content = paymentRepository.findPage(tenantId, size, offset)
                .map(entity -> toResponse(entity, "Payment listed"))
                .collectList();
        Mono<Long> total = paymentRepository.countByTenant(tenantId);

        return Mono.zip(content, total)
                .map(tuple -> new PageResponse<>(
                        tuple.getT1(), page, size, tuple.getT2(),
                        (int) Math.ceil((double) tuple.getT2() / size),
                        Map.of("self", new Link("/api/v1/payments?page=" + page + "&size=" + size, "GET"))));
    }

    private void validate(PaymentCreateRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "SAME_ACCOUNT", "fromAccountId and toAccountId cannot be same");
        }
    }

    private ProcessorRequest toProcessorRequest(PaymentEntity entity) {
        return new ProcessorRequest(entity.getPaymentId(), entity.getFromAccountId(), entity.getToAccountId(), entity.getAmount(), entity.getCurrency());
    }

    private PaymentResponse toResponse(PaymentEntity p, String message) {
        return new PaymentResponse(p.getPaymentId(), p.getTenantId(), p.getFromAccountId(), p.getToAccountId(),
                p.getAmount(), p.getCurrency(), p.getStatus().name(), message, p.getCreatedAt(),
                Map.of(
                        "self", new Link("/api/v1/payments/" + p.getPaymentId(), "GET"),
                        "audit", new Link("/api/v1/audit/payments/" + p.getPaymentId(), "GET")
                ));
    }

    private Mono<PaymentResponse> cache(PaymentResponse response) {
        return toJson(response)
                .flatMap(json -> redis.opsForValue().set("payment:" + response.paymentId(), json, Duration.ofMinutes(10)))
                .thenReturn(response);
    }

    private Mono<String> toJson(Object object) {
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(object));
    }

    private <T> Mono<T> fromJson(String json, Class<T> type) {
        return Mono.fromCallable(() -> objectMapper.readValue(json, type));
    }
}
