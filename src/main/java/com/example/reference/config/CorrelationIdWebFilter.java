package com.example.reference.config;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdWebFilter implements WebFilter {
    public static final String HEADER = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders().getFirst(HEADER);
        if (correlationId == null || correlationId.isBlank()) correlationId = UUID.randomUUID().toString();
        exchange.getResponse().getHeaders().set(HEADER, correlationId);
        String finalCorrelationId = correlationId;
        return chain.filter(exchange)
                .doFirst(() -> MDC.put(HEADER, finalCorrelationId))
                .doFinally(signal -> MDC.remove(HEADER));
    }
}
