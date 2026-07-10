# Production-Grade Spring Boot Multi-Module Banking Integration Reference

A Principal Engineer / Staff Engineer / Integration Architect interview reference project covering REST, WebFlux, idempotency, retry, rate limiting, bulkhead, circuit breaker, Kafka, correlation ID, observability, outbox, caching, Docker, Kubernetes, GCP, Harness, autoscaling, and production configuration.

## Architecture
```mermaid
flowchart TD
  Client[Mobile/Web/Partner] --> GW[api-gateway-service]
  GW --> Pay[payment-service]
  Pay --> Core[core-processor-adapter-service - FIS/FiServ simulator]
  Pay --> Kafka[(Kafka payments.events)]
  Kafka --> Notif[notification-service]
  Pay --> Redis[(Redis cache)]
  Pay --> PG[(PostgreSQL - production target)]
  Pay --> Prom[Prometheus]
  Core --> Prom
  Notif --> Prom
  Prom --> Graf[Grafana]
```

## Modules
- `shared-library`: common DTOs, error model, correlation filter, WebClient correlation propagation, exception model.
- `api-gateway-service`: Spring Cloud Gateway routing, correlation propagation, edge entry point.
- `payment-service`: payment REST API, idempotency, state machine, WebFlux processor client, Resilience4j, Kafka outbox-style event publishing, rate limiter, metrics.
- `core-processor-adapter-service`: slow/unreliable core processor simulator.
- `notification-service`: Kafka consumer with idempotent event handling.

## Run
```bash
mvn clean package
docker compose up --build
```

## Create Payment
```bash
curl -X POST http://localhost:8080/api/v1/payments   -H 'Content-Type: application/json'   -H 'X-Tenant-Id: bank1'   -H 'X-Correlation-Id: demo-1'   -H 'Idempotency-Key: idem-123'   -d '{"fromAccountId":"ACC100","toAccountId":"ACC200","amount":"2500.00","currency":"INR"}'
```

## Interview talking points
- Idempotency: `tenantId + idempotencyKey` unique boundary; same payload replays, different payload conflicts.
- Retry: retry only transient errors; do not retry validation/business errors; payment retry needs stable processor/idempotency key.
- Circuit breaker: protects API when FIS/FiServ is down; prevents cascading failures and retry storms.
- Timeout: timeout does not mean transaction failure; it may mean unknown outcome, so mark `PENDING_RECONCILIATION`.
- Kafka: assume at-least-once; consumer must be idempotent.
- Correlation ID: propagate across HTTP, Kafka, logs, traces, and error responses.
- Observability: include technical metrics and business metrics like pending reconciliation, duplicate replay, fallback count.
- Cache: cache improves safe reads only; it must not become source of financial truth.
- WebFlux: useful only if the end-to-end path is non-blocking; avoid `.block()`.
