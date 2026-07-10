# Principal WebFlux Reference Microservice

A single Spring Boot WebFlux microservice that demonstrates production-style enterprise integration concepts for Principal Engineer / Staff Engineer / Integration Architect interviews.

## What It Covers

- Spring Boot 3.x + Java 21
- Spring WebFlux REST APIs
- PostgreSQL through R2DBC
- Reactive MongoDB audit log
- Redis reactive cache
- Kafka producer/consumer
- OpenAPI + Swagger UI
- Basic security with Spring Security WebFlux
- Correlation ID propagation
- Structured JSON logging
- Reactive transactions using TransactionalOperator
- Idempotency table and replay/conflict behavior
- Transactional outbox pattern
- Circuit breaker, retry, rate limiter, time limiter, bulkhead
- Fallback to `PENDING_RECONCILIATION`
- Pagination
- HATEOAS-style `_links`
- Actuator + Prometheus metrics
- Docker Compose
- Kubernetes manifests
- OpenShift/OCP Route and deployment notes
- GitHub Actions CI
- Harness pipeline sample

## Architecture

```mermaid
flowchart TD
    Client[Client / Partner / Mobile]
    API[Spring WebFlux Payment API]
    PG[(PostgreSQL R2DBC)]
    Mongo[(MongoDB Audit)]
    Redis[(Redis Cache)]
    Kafka[(Kafka)]
    Processor[External Processor REST / Simulator]
    Prom[Prometheus]
    Grafana[Grafana]

    Client --> API
    API --> PG
    API --> Mongo
    API --> Redis
    API --> Kafka
    API --> Processor
    API --> Prom
    Prom --> Grafana
```

## Run Locally With Docker Compose

```bash
mvn clean package -DskipTests
docker compose up --build
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

Prometheus metrics:

```text
http://localhost:8080/actuator/prometheus
```

## Security

Basic auth for demo:

```text
username: admin
password: admin
```

## Create Payment

```bash
curl -u admin:admin -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "X-Tenant-Id: bank1" \
  -H "X-Correlation-Id: corr-001" \
  -H "Idempotency-Key: idem-001" \
  -d '{
    "fromAccountId": "ACC100",
    "toAccountId": "ACC200",
    "amount": 2500.00,
    "currency": "INR"
  }'
```

## Same Idempotency Key Replay

Repeat the same request with same body and same `Idempotency-Key`; the service returns the stored response.

## Same Idempotency Key Conflict

Repeat the same `Idempotency-Key` with a different body; the service returns `409 IDEMPOTENCY_CONFLICT`.

## Pagination

```bash
curl -u admin:admin \
  -H "X-Tenant-Id: bank1" \
  "http://localhost:8080/api/v1/payments?page=0&size=10"
```

## Simulate External Processor Failure

Set this in `application.yml` or as an env var:

```text
external.processor.simulation-mode=timeout
```

Supported modes:

- `success`
- `slow`
- `timeout`
- `fail`

On timeout/failure, fallback returns `PENDING_RECONCILIATION`. This is the correct banking behavior because timeout does not prove transaction failure.

## Principal Engineer Talking Points

### Why WebFlux?
Useful for high-concurrency I/O paths when downstream drivers are non-blocking. This project uses R2DBC, Reactive Mongo, Reactive Redis, and WebClient. Kafka listener remains imperative because Spring Kafka is listener-container based.

### Why PostgreSQL + MongoDB?
PostgreSQL stores transactional truth: payment, idempotency, outbox. MongoDB stores audit documents and flexible event history.

### Why Redis?
Redis is used as a read cache for payment lookup. Cache is not financial truth. PostgreSQL remains source of truth.

### Why Idempotency?
Payment clients retry after network timeouts. Idempotency prevents duplicate debits and supports replay of previous result.

### Why Outbox?
Database update and Kafka publish cannot be atomically committed together without complex distributed transactions. Outbox stores the event in the same DB transaction, and a publisher sends it later.

### Why Pending Reconciliation?
A timeout from processor does not mean failure. The processor may have completed the transaction. Marking pending reconciliation is safer than retrying blindly or returning fake success.

### Why Circuit Breaker / Retry / Bulkhead?
They prevent cascading failure. Retry handles transient issues, circuit breaker fails fast during outage, bulkhead isolates capacity, rate limiter protects dependencies, and timeout bounds latency.

## Production Hardening Checklist

- Use OAuth2/JWT instead of demo Basic auth.
- Use mTLS for partner/core processor calls.
- Move secrets to Vault, GCP Secret Manager, or Kubernetes secrets.
- Replace demo simulator with real processor endpoint.
- Add DLQ topic and replay tooling.
- Add idempotency TTL cleanup job.
- Add outbox lag dashboard and alert.
- Add KEDA/HPA scaling on RPS, CPU, and Kafka lag.
- Add SLOs: latency, error rate, pending reconciliation rate.
- Add runbooks for processor outage, Kafka lag, DB contention, Redis outage.
