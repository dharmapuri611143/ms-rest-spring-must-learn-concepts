package com.example.reference.api;

import com.example.reference.model.PageResponse;
import com.example.reference.model.PaymentCreateRequest;
import com.example.reference.model.PaymentResponse;
import com.example.reference.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Create payment with idempotency support")
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<PaymentResponse> createPayment(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody PaymentCreateRequest request) {
        return paymentService.createPayment(tenantId, idempotencyKey, request);
    }

    @Operation(summary = "Get payment by paymentId with Redis cache")
    @GetMapping("/{paymentId}")
    public Mono<PaymentResponse> getPayment(@PathVariable String paymentId) {
        return paymentService.getPayment(paymentId);
    }

    @Operation(summary = "Paginated payment listing")
    @GetMapping
    public Mono<PageResponse<PaymentResponse>> listPayments(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return paymentService.listPayments(tenantId, page, size);
    }
}
