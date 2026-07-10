package com.example.principal.core.api;

import java.time.Duration;
import java.util.UUID;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/processor/v1/payments")
public class CoreProcessorController {
    @PostMapping
    public Mono<ProcessorResponse> submit(@RequestHeader(value = "X-Simulate-Mode", required = false) String mode, @RequestBody ProcessorPaymentRequest request) {
        if ("fail".equalsIgnoreCase(mode)) return Mono.error(new IllegalStateException("Simulated processor failure"));
        if ("timeout".equalsIgnoreCase(mode))
            return Mono.delay(Duration.ofSeconds(5)).thenReturn(new ProcessorResponse(UUID.randomUUID().toString(), "ACCEPTED"));
        if ("slow".equalsIgnoreCase(mode))
            return Mono.delay(Duration.ofSeconds(2)).thenReturn(new ProcessorResponse(UUID.randomUUID().toString(), "ACCEPTED"));
        return Mono.just(new ProcessorResponse(UUID.randomUUID().toString(), "ACCEPTED"));
    }
}
