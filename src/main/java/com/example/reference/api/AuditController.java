package com.example.reference.api;

import com.example.reference.mongo.AuditDocument;
import com.example.reference.mongo.AuditRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {
    private final AuditRepository auditRepository;

    public AuditController(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Operation(summary = "Fetch audit events for payment from MongoDB")
    @GetMapping("/payments/{paymentId}")
    public Flux<AuditDocument> paymentAudit(@PathVariable String paymentId) {
        return auditRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId);
    }
}
