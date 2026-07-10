# Interview Notes

1. Idempotency protects payment APIs from duplicate side effects.
2. Retry without idempotency is dangerous for commands.
3. Circuit breaker prevents cascading failure when processor is down.
4. Timeout means unknown outcome; use pending reconciliation.
5. Kafka consumers must be idempotent.
6. Correlation ID enables cross-service debugging.
7. Observability must include business metrics, not only CPU/memory.
8. Cache must not become financial source of truth.
9. WebFlux helps when the dependency path is non-blocking.
10. Production readiness includes SLOs, runbooks, autoscaling, canary and rollback.
