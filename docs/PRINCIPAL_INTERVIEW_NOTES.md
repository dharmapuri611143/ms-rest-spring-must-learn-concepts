# Principal Interview Notes

## WebFlux
Use WebFlux when the full path is non-blocking. This project uses R2DBC, Reactive Mongo, Reactive Redis, and WebClient. Kafka remains listener based.

## Transactions
PostgreSQL payment, idempotency, and outbox records are protected with `TransactionalOperator`. Mongo and Kafka are outside the DB transaction; outbox protects message reliability.

## Resilience
- Retry only transient failures.
- Timeout bounds latency.
- Circuit breaker fails fast during outage.
- Bulkhead limits concurrent dependency pressure.
- Rate limiter protects dependency capacity.
- Fallback uses `PENDING_RECONCILIATION` for safe money movement behavior.

## Cache
Redis is used for read acceleration. It is not the source of financial truth.

## Security
Basic auth is only a runnable reference. Production should use OAuth2/JWT, mTLS, secrets management, and least privilege.

## Observability
Expose technical and business metrics. Business metrics matter: idempotency replay, pending reconciliation, outbox publish errors, Kafka consumed events.
