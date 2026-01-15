# High-Scalability & Performance Architecture
## B2B Import–Export & Shipping Marketplace

This document outlines the architectural decisions and scalability strategies implemented to support tens of thousands of concurrent users and high-volume trade data.

## 🏗️ System Architecture

```
                    ┌─────────────────────────────────────────────────┐
                    │              Cloud Load Balancer                │
                    │         (AWS ALB / Azure App Gateway)           │
                    └─────────────────────┬───────────────────────────┘
                                          │
                    ┌─────────────────────┼───────────────────────────┐
                    │                     │                           │
              ┌─────▼─────┐       ┌───────▼───────┐           ┌───────▼───────┐
              │ Instance 1│       │  Instance 2   │    ...    │  Instance N   │
              │ (Spring)  │       │   (Spring)    │           │   (Spring)    │
              └─────┬─────┘       └───────┬───────┘           └───────┬───────┘
                    │                     │                           │
                    └─────────────────────┼───────────────────────────┘
                                          │
        ┌─────────────┬───────────────────┼───────────────────┬─────────────┐
        │             │                   │                   │             │
  ┌─────▼─────┐ ┌─────▼─────┐     ┌───────▼───────┐   ┌───────▼───────┐     │
  │   Redis   │ │   Kafka   │     │ MySQL Writer  │   │ MySQL Readers │     │
  │  Cluster  │ │  (Future) │     │   (Primary)   │   │  (Replicas)   │     │
  └───────────┘ └───────────┘     └───────────────┘   └───────────────┘     │
                                                                            │
                                                                    ┌───────▼───────┐
                                                                    │  S3 / Blob    │
                                                                    │   Storage     │
                                                                    └───────────────┘
```

## 🚀 Scalability Strategy

### 1. Application Layer (Stateless & Horizontal)
- **JWT Authentication**: Sessions are stored client-side in secure JWTs, allowing any application instance to handle any request.
- **Configurable Thread Pools**: Dedicated executors for standard tasks (`taskExecutor`) and high-priority notifications (`emailExecutor`) prevent thread starvation.
- **Circuit Breakers**: Resilience4j protects the system from cascading failures when external services (e.g., freight calculators) are slow or down.
- **Graceful Shutdown**: Configured 30s shutdown phase to drain connections before termination.

### 2. Database Optimization
- **Connection Pooling**: HikariCP configured with 20 max connections, 5 min idle, optimized timeouts.
- **JPA Batching**: Enabled `hibernate.jdbc.batch_size=25` and `order_inserts` to optimize bulk operations.
- **Indexing Strategy**: Comprehensive indexes on all high-traffic tables (see `V2__performance_indexes.sql`).
- **Pagination**: All list endpoints use Spring Data Pagination to avoid memory exhaustion.

### 3. Multi-Level Caching
- **Redis (Global)**: Distributed cache for Products (30min TTL) and Companies (12hr TTL).
- **Caffeine (Local)**: Fast, in-memory fallback cache for metadata.
- **Cache Invalidation**: `@CacheEvict` on write operations maintains data freshness.

### 4. Scalable File Handling
- **Storage Abstraction**: `StorageService` interface enables switching to S3/Azure Blob without code changes.
- **Signed URLs**: Documents served via time-limited signed URLs, offloading to cloud providers.

### 5. Asynchronous & Event-Driven
- **Event-Driven Architecture**: Domain events decouple heavy operations from request threads.
- **Kafka-Ready**: `EventPublisher` interface prepared for Kafka migration.
- **WebSocket Scalability**: STOMP broker can be backed by Redis for multi-instance sync.

## 📈 Scalability Roadmap

| Phase | Users | Traffic | Key Milestones | Est. Cost |
|-------|-------|---------|----------------|-----------|
| **MVP** | 1K MAU | 100K req/day | Redis, Async Tasks, Connection Pooling | $250/mo |
| **Growth** | 10K MAU | 1M req/day | Read Replicas, Full-text Search, CDN | $1,400/mo |
| **Scale** | 100K MAU | 10M req/day | DB Sharding, Elasticsearch, Multi-region | $6,750/mo |
| **Enterprise** | 1M+ MAU | 100M req/day | Kafka, Microservices (if needed), Global CDN | $33K+/mo |

## 🧪 Load Testing Targets

| Metric | MVP | Growth | Scale | Enterprise |
|--------|-----|--------|-------|------------|
| p95 Latency | < 2s | < 1s | < 500ms | < 200ms |
| p99 Latency | < 5s | < 2s | < 1s | < 500ms |
| Throughput | 50 RPS | 500 RPS | 2000 RPS | 10000 RPS |
| Error Rate | < 1% | < 0.5% | < 0.1% | < 0.01% |

## ⚖️ Auto-Scaling Triggers

| Metric | Scale-Out | Scale-In |
|--------|-----------|----------|
| CPU | > 70% for 3 min | < 30% for 10 min |
| Memory | > 80% for 3 min | < 40% for 10 min |
| p95 Latency | > 2s for 5 min | < 500ms for 15 min |
| HTTP 429 Rate | > 5% | N/A |

**Limits**: Min 2 instances (HA), Max 20 instances (cost control)

## 📚 Related Documentation

- [Load Testing Plan](docs/LOAD_TESTING_PLAN.md)
- [Auto-Scaling Policies](docs/AUTO_SCALING_POLICIES.md)
- [Cloud Cost Projection](docs/CLOUD_COST_PROJECTION.md)
- [Kafka-Ready Architecture](docs/KAFKA_READY_ARCHITECTURE.md)
- [Database Indexes](backend/src/main/resources/db/migration/V2__performance_indexes.sql)

## ⚠️ Performance Risk Mitigation

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|------------|
| DB Connection Exhaustion | Medium | High | HikariCP limits, read replicas |
| Memory Leaks | Low | High | Soak testing, JVM monitoring |
| Cascading Failures | Medium | Critical | Circuit breakers, bulkheads |
| DDoS Attack | Low | Critical | WAF, rate limiting, CDN |
| Slow Queries | High | Medium | Indexing, query optimization |

---
*Document Version: 2.0 | Last Updated: 2026-01-04*
*Developed by Orchids for TradeHub Marketplace Platform*
