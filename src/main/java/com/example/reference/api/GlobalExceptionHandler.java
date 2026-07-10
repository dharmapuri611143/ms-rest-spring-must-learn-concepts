package com.example.reference.api;

import com.example.reference.model.ApiError;
import com.example.reference.support.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Mono<ApiError> business(BusinessException ex, ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(ex.status());
        return Mono.just(new ApiError(ex.code(), ex.getMessage(), correlation(exchange), Instant.now()));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<ApiError> generic(Exception ex, ServerWebExchange exchange) {
        return Mono.just(new ApiError("INTERNAL_ERROR", "Unexpected error", correlation(exchange), Instant.now()));
    }

    private String correlation(ServerWebExchange exchange) {
        return exchange.getRequest().getHeaders().getFirst("X-Correlation-Id");
    }
}
