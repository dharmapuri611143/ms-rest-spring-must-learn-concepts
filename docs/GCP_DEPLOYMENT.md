# GCP Deployment Notes

Use Artifact Registry, GKE or Cloud Run, Cloud SQL for PostgreSQL, Memorystore for Redis, Secret Manager, Cloud Logging/Monitoring, and Workload Identity. GKE is better when you need service mesh, Kafka clients, HPA/KEDA, network policy, pod disruption budgets, and canary control. Cloud Run is suitable for stateless HTTP services with VPC connector and controlled concurrency.
