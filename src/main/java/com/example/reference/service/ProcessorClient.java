package com.example.reference.service;

import com.example.reference.model.ProcessorRequest;
import com.example.reference.model.ProcessorResponse;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class ProcessorClient {
    private final WebClient webClient;

    public ProcessorClient(WebClient.Builder builder, @Value("${external.processor.base-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    @CircuitBreaker(name = "processor", fallbackMethod = "processorFallback")
    @Retry(name = "processor")
    @RateLimiter(name = "processor")
    @Bulkhead(name = "processor", type = Bulkhead.Type.SEMAPHORE)
    @TimeLimiter(name = "processor")
    public Mono<ProcessorResponse> submit(ProcessorRequest request) {
        return webClient.post()
                .uri("/simulator/processor/payments")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ProcessorResponse.class)
                .timeout(Duration.ofSeconds(2));
    }

    public Mono<ProcessorResponse> processorFallback(ProcessorRequest request, Throwable ex) {
        return Mono.just(new ProcessorResponse("UNKNOWN", "PENDING_RECONCILIATION", ex.getClass().getSimpleName()));
    }
}
