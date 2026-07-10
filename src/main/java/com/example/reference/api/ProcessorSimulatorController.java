package com.example.reference.api;

import com.example.reference.model.ProcessorRequest;
import com.example.reference.model.ProcessorResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/simulator/processor")
public class ProcessorSimulatorController {
    @Value("${external.processor.simulation-mode:success}")
    private String simulationMode;

    @PostMapping("/payments")
    public Mono<ProcessorResponse> submit(@RequestBody ProcessorRequest request) {
        return switch (simulationMode.toLowerCase()) {
            case "slow" -> Mono.delay(Duration.ofSeconds(3)).thenReturn(success());
            case "timeout" -> Mono.delay(Duration.ofSeconds(10)).thenReturn(success());
            case "fail" -> Mono.error(new IllegalStateException("simulated processor failure"));
            default -> Mono.just(success());
        };
    }

    private ProcessorResponse success() {
        return new ProcessorResponse(UUID.randomUUID().toString(), "ACCEPTED", "processor accepted payment");
    }
}
