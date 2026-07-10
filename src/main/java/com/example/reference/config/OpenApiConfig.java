package com.example.reference.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI api() {
        return new OpenAPI().info(new Info()
                .title("Principal WebFlux Reference Service")
                .version("1.0.0")
                .description("Reference microservice with WebFlux, Postgres, Mongo, Redis, Kafka, security, resilience, observability and deployment artifacts."));
    }
}
