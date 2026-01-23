# Infrastructure Scalability Plan

**Teleport B2B Import-Export Marketplace**

**Version:** 1.0  
**Last Updated:** January 20, 2026

---

## 1. Current Architecture Baseline

### 1.1 Current Deployment

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                      CURRENT ARCHITECTURE (MVP)                             │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────────────┐                                                    │
│  │   Load Balancer     │                                                    │
│  │   (Cloud LB)        │                                                    │
│  └──────────┬──────────┘                                                    │
│             │                                                               │
│             ▼                                                               │
│  ┌──────────────────────────────────────────────────────────┐              │
│  │              Application Tier (Kubernetes)               │              │
│  │                                                          │              │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐      │              │
│  │  │   Pod 1     │  │   Pod 2     │  │   Pod 3     │      │              │
│  │  │ teleport-api│  │ teleport-api│  │ teleport-api│      │              │
│  │  └─────────────┘  └─────────────┘  └─────────────┘      │              │
│  │                                                          │              │
│  └──────────────────────────────────────────────────────────┘              │
│             │                                                               │
│             ▼                                                               │
│  ┌──────────────────────────────────────────────────────────┐              │
│  │                    Data Tier                              │              │
│  │                                                          │              │
│  │  ┌─────────────┐              ┌─────────────┐            │              │
│  │  │   MySQL     │              │    Redis    │            │              │
│  │  │  Primary    │              │   (Cache)   │            │              │
│  │  │   (RDS)     │              │             │            │              │
│  │  └─────────────┘              └─────────────┘            │              │
│  │                                                          │              │
│  └──────────────────────────────────────────────────────────┘              │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Current Capacity

| Component | Current Spec | Capacity Est. | Utilization |
|-----------|--------------|---------------|-------------|
| **API Pods** | 3 × 2 vCPU, 4 GB RAM | ~200 req/s | 30% |
| **MySQL** | db.r6g.large (2 vCPU, 16 GB) | ~500 QPS | 40% |
| **Redis** | cache.r6g.large (2 vCPU, 13 GB) | ~10K ops/s | 10% |
| **Storage** | 500 GB SSD | 500 GB | 15% |

### 1.3 Current Limits

| Metric | Current Limit | Notes |
|--------|---------------|-------|
| Concurrent Users | ~2,000 | Before degradation |
| Requests/Second | ~200 | API tier bottleneck |
| Database Connections | 100 (pool) | HikariCP default |
| File Uploads | 10 MB max | Per-request limit |

---

## 2. Scaled Architecture (10,000+ Users)

### 2.1 Target Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    SCALED ARCHITECTURE (10K+ Users)                         │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────────────┐     ┌─────────────────────┐                       │
│  │        CDN          │     │    WAF / DDoS       │                       │
│  │   (CloudFront)      │     │   (AWS Shield)      │                       │
│  └──────────┬──────────┘     └──────────┬──────────┘                       │
│             │                           │                                   │
│             └────────────┬──────────────┘                                   │
│                          │                                                  │
│                          ▼                                                  │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                    Application Load Balancer                         │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                          │                                                  │
│          ┌───────────────┼───────────────┐                                 │
│          │               │               │                                  │
│          ▼               ▼               ▼                                  │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                         │
│  │  AZ-1       │  │  AZ-2       │  │  AZ-3       │                         │
│  │             │  │             │  │             │                         │
│  │ ┌─────────┐ │  │ ┌─────────┐ │  │ ┌─────────┐ │                         │
│  │ │ Pod 1-3 │ │  │ │ Pod 4-6 │ │  │ │ Pod 7-9 │ │                         │
│  │ └─────────┘ │  │ └─────────┘ │  │ └─────────┘ │                         │
│  └─────────────┘  └─────────────┘  └─────────────┘                         │
│          │               │               │                                  │
│          └───────────────┼───────────────┘                                 │
│                          │                                                  │
│                          ▼                                                  │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                       DATA TIER                                      │   │
│  │                                                                      │   │
│  │  ┌───────────────────────────────────────────────────────────────┐  │   │
│  │  │                    MySQL Cluster                               │  │   │
│  │  │                                                                │  │   │
│  │  │  ┌─────────────┐   ┌─────────────┐   ┌─────────────┐         │  │   │
│  │  │  │   PRIMARY   │   │  REPLICA 1  │   │  REPLICA 2  │         │  │   │
│  │  │  │   (Write)   │──▶│   (Read)    │   │   (Read)    │         │  │   │
│  │  │  │             │   │             │   │             │         │  │   │
│  │  │  └─────────────┘   └─────────────┘   └─────────────┘         │  │   │
│  │  │                                                                │  │   │
│  │  └───────────────────────────────────────────────────────────────┘  │   │
│  │                                                                      │   │
│  │  ┌───────────────────────────────────────────────────────────────┐  │   │
│  │  │                    Redis Cluster                               │  │   │
│  │  │                                                                │  │   │
│  │  │  ┌─────────────┐   ┌─────────────┐   ┌─────────────┐         │  │   │
│  │  │  │   Primary   │   │  Replica 1  │   │  Replica 2  │         │  │   │
│  │  │  │             │──▶│             │   │             │         │  │   │
│  │  │  └─────────────┘   └─────────────┘   └─────────────┘         │  │   │
│  │  │                                                                │  │   │
│  │  └───────────────────────────────────────────────────────────────┘  │   │
│  │                                                                      │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 Infrastructure Changes Required

| Change | Priority | Effort | Impact |
|--------|----------|--------|--------|
| **Add MySQL Read Replicas (2)** | HIGH | Medium | 3× read capacity |
| **Implement Read/Write Splitting** | HIGH | Medium | Reduce primary load |
| **Increase Connection Pool** | HIGH | Low | Support more concurrent |
| **Add Redis Cluster Mode** | MEDIUM | Medium | HA + capacity |
| **Horizontal Pod Autoscaler** | HIGH | Low | Auto-scale API tier |
| **Multi-AZ Deployment** | HIGH | Medium | High availability |
| **Add CDN for Static Assets** | MEDIUM | Low | Reduce origin load |
| **Implement WAF** | HIGH | Medium | DDoS protection |

---

## 3. MySQL Read Replica Strategy

### 3.1 Replication Topology

```
                    ┌─────────────────┐
                    │   PRIMARY       │
                    │  (AZ-1, Write)  │
                    │                 │
                    │  db.r6g.xlarge  │
                    │  4 vCPU, 32GB   │
                    └────────┬────────┘
                             │ Async Replication
              ┌──────────────┼──────────────┐
              │              │              │
              ▼              ▼              ▼
     ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
     │  REPLICA 1  │ │  REPLICA 2  │ │  REPLICA 3  │
     │   (AZ-2)    │ │   (AZ-3)    │ │ (Failover)  │
     │             │ │             │ │             │
     │ db.r6g.large│ │ db.r6g.large│ │ db.r6g.large│
     │ 2 vCPU, 16GB│ │ 2 vCPU, 16GB│ │ 2 vCPU, 16GB│
     └─────────────┘ └─────────────┘ └─────────────┘
```

### 3.2 Read/Write Separation

**Application Configuration:**

```yaml
# application-production.yml
spring:
  datasource:
    # Primary (Write)
    write:
      url: jdbc:mysql://mysql-primary.internal:3306/teleport
      username: ${DB_WRITE_USER}
      password: ${DB_WRITE_PASSWORD}
      hikari:
        maximum-pool-size: 30
        minimum-idle: 10
    
    # Read Replicas
    read:
      url: jdbc:mysql://mysql-read.internal:3306/teleport
      username: ${DB_READ_USER}
      password: ${DB_READ_PASSWORD}
      hikari:
        maximum-pool-size: 50
        minimum-idle: 20

  jpa:
    properties:
      hibernate:
        connection:
          provider_disables_autocommit: true
```

**Routing Configuration:**

```java
@Configuration
public class DataSourceRoutingConfig {
    
    @Bean
    @Primary
    public DataSource routingDataSource(
            @Qualifier("writeDataSource") DataSource writeDataSource,
            @Qualifier("readDataSource") DataSource readDataSource) {
        
        RoutingDataSource routingDataSource = new RoutingDataSource();
        
        Map<Object, Object> dataSources = new HashMap<>();
        dataSources.put(DataSourceType.WRITE, writeDataSource);
        dataSources.put(DataSourceType.READ, readDataSource);
        
        routingDataSource.setTargetDataSources(dataSources);
        routingDataSource.setDefaultTargetDataSource(writeDataSource);
        
        return routingDataSource;
    }
}

public class RoutingDataSource extends AbstractRoutingDataSource {
    @Override
    protected Object determineCurrentLookupKey() {
        return TransactionSynchronizationManager.isCurrentTransactionReadOnly() 
            ? DataSourceType.READ 
            : DataSourceType.WRITE;
    }
}
```

**Service Layer Pattern:**

```java
@Service
public class RFQService {
    
    // Write operations go to primary
    @Transactional
    public RFQ createRFQ(User creator, RFQ rfq) {
        return rfqRepository.save(rfq);
    }
    
    // Read operations go to replica
    @Transactional(readOnly = true)
    public List<RFQ> getOpenRFQs() {
        return rfqRepository.findAllByStatus(RFQ.RfqStatus.OPEN);
    }
}
```

### 3.3 Read Replica Considerations

| Aspect | Consideration |
|--------|---------------|
| **Replication Lag** | Typically < 100ms; monitor `Seconds_Behind_Master` |
| **Consistency** | Read-your-writes: Route recent writes to primary for same user |
| **Failover** | Replica can be promoted; automate with RDS Multi-AZ |
| **Connection Pooling** | Separate pools for read/write (30 write, 50 read) |
| **Query Routing** | Use `@Transactional(readOnly = true)` consistently |

---

## 4. Connection Pooling Configuration

### 4.1 HikariCP Configuration

```yaml
spring:
  datasource:
    hikari:
      # Pool sizing
      maximum-pool-size: 50
      minimum-idle: 10
      
      # Connection lifecycle
      idle-timeout: 300000        # 5 minutes
      max-lifetime: 1800000       # 30 minutes
      connection-timeout: 30000    # 30 seconds
      
      # Validation
      validation-timeout: 5000
      
      # Leak detection
      leak-detection-threshold: 60000  # 1 minute
      
      # Performance
      pool-name: TeleportHikariPool
      auto-commit: true
      
      # Metrics
      register-mbeans: true
```

### 4.2 Pool Sizing Formula

```
Optimal Pool Size = (core_count * 2) + effective_spindle_count

For cloud databases (SSD):
- Primary: ~30 connections (4 × 2 = 8, adjusted for workload)
- Replicas: ~50 connections (more read-heavy)
- Total across pods: Pool / Pods (e.g., 50 / 5 = 10 per pod max)
```

### 4.3 Monitoring Pool Health

```java
@Component
public class ConnectionPoolMetrics {
    
    private final HikariDataSource dataSource;
    private final MeterRegistry registry;
    
    @Scheduled(fixedRate = 10000) // Every 10 seconds
    public void recordMetrics() {
        HikariPoolMXBean poolBean = dataSource.getHikariPoolMXBean();
        
        registry.gauge("hikaricp.connections.active", poolBean.getActiveConnections());
        registry.gauge("hikaricp.connections.idle", poolBean.getIdleConnections());
        registry.gauge("hikaricp.connections.total", poolBean.getTotalConnections());
        registry.gauge("hikaricp.connections.pending", poolBean.getThreadsAwaitingConnection());
    }
}
```

---

## 5. Backup and Recovery

### 5.1 Backup Strategy

| Component | Method | Frequency | Retention | RTO | RPO |
|-----------|--------|-----------|-----------|-----|-----|
| **MySQL (RDS)** | Automated snapshots | Daily | 35 days | 4h | 24h |
| **MySQL (RDS)** | Point-in-time recovery | Continuous | 7 days | 1h | 5 min |
| **MySQL (Cross-Region)** | Manual snapshot copy | Weekly | 90 days | 8h | 7d |
| **Redis** | RDB snapshots | Hourly | 7 days | 30m | 1h |
| **Redis** | AOF persistence | Continuous | N/A | 15m | 1s |
| **Documents (S3)** | Cross-region replication | Continuous | Indefinite | 1h | 0 |
| **Audit Logs** | S3 archive | Daily | 7 years | 24h | 24h |

### 5.2 Backup Verification

**Monthly Verification Procedure:**

```bash
#!/bin/bash
# backup_verification.sh

# 1. Restore snapshot to test environment
aws rds restore-db-instance-from-db-snapshot \
  --db-instance-identifier teleport-backup-test \
  --db-snapshot-identifier ${LATEST_SNAPSHOT}

# 2. Wait for availability
aws rds wait db-instance-available \
  --db-instance-identifier teleport-backup-test

# 3. Run verification queries
mysql -h ${TEST_ENDPOINT} -u admin -p${PASSWORD} -e "
  SELECT COUNT(*) FROM users;
  SELECT COUNT(*) FROM rfqs;
  SELECT COUNT(*) FROM audit_logs;
  SELECT MAX(created_at) FROM audit_logs;
"

# 4. Verify data integrity
./verify_backup_integrity.sh

# 5. Cleanup
aws rds delete-db-instance \
  --db-instance-identifier teleport-backup-test \
  --skip-final-snapshot
```

### 5.3 Recovery Procedures

**Point-in-Time Recovery:**
```bash
# Recover to specific timestamp
aws rds restore-db-instance-to-point-in-time \
  --source-db-instance-identifier teleport-primary \
  --target-db-instance-identifier teleport-recovery \
  --restore-time 2026-01-20T10:30:00Z
```

**Failover to Read Replica:**
```bash
# Promote replica to primary
aws rds promote-read-replica \
  --db-instance-identifier teleport-replica-1

# Update application configuration
kubectl set env deployment/teleport-api \
  DB_WRITE_HOST=teleport-replica-1.internal
```

---

## 6. Scaling Thresholds and Limits

### 6.1 Scaling Triggers

| Metric | Scale Up Trigger | Scale Down Trigger | Cooldown |
|--------|------------------|-------------------|----------|
| **CPU (Pods)** | > 70% for 3 min | < 30% for 10 min | 5 min |
| **Memory (Pods)** | > 80% for 5 min | < 40% for 15 min | 5 min |
| **Request Rate** | > 100 req/s per pod | < 20 req/s per pod | 10 min |
| **Connection Pool** | > 80% utilization | < 40% utilization | 15 min |

### 6.2 Horizontal Pod Autoscaler

```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: teleport-api-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: teleport-api
  minReplicas: 3
  maxReplicas: 20
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
  - type: Pods
    pods:
      metric:
        name: http_requests_per_second
      target:
        type: AverageValue
        averageValue: 100
  behavior:
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
      - type: Percent
        value: 10
        periodSeconds: 60
    scaleUp:
      stabilizationWindowSeconds: 0
      policies:
      - type: Percent
        value: 100
        periodSeconds: 15
```

### 6.3 Database Scaling Limits

| Scale | Users | Configuration | When to Consider Next |
|-------|-------|---------------|----------------------|
| **Current** | 0-5K | 1 Primary | > 70% CPU sustained |
| **Phase 1** | 5K-10K | 1 Primary + 2 Replicas | > 70% write IOPS |
| **Phase 2** | 10K-25K | Larger primary + 3 Replicas | > 10K QPS |
| **Phase 3** | 25K-100K | Read replicas + Caching layer | Complex query patterns |
| **Sharding** | 100K+ | Horizontal sharding | When single-node limits reached |

### 6.4 Risk Limits Before Sharding Required

| Metric | Current | Comfortable Limit | Sharding Trigger |
|--------|---------|-------------------|------------------|
| **Total Users** | ~1K | 50K | > 100K |
| **Active RFQs** | ~500 | 50K | > 200K |
| **Monthly Transactions** | ~1K | 100K | > 500K |
| **Database Size** | 5 GB | 500 GB | > 1 TB |
| **Write IOPS** | 100 | 5K | > 10K |
| **Read QPS** | 200 | 10K | > 50K |

---

## 7. Capacity Planning

### 7.1 Growth Assumptions

| Metric | Current | 6 Months | 12 Months | 24 Months |
|--------|---------|----------|-----------|-----------|
| **Registered Users** | 1,000 | 10,000 | 50,000 | 200,000 |
| **DAU** | 100 | 1,000 | 5,000 | 20,000 |
| **RFQs/Month** | 500 | 5,000 | 25,000 | 100,000 |
| **API Requests/Day** | 50K | 500K | 2.5M | 10M |

### 7.2 Cost Projections

| Phase | Monthly Cost | Components |
|-------|--------------|------------|
| **Current (MVP)** | ~$500 | 1 Primary DB, 3 API pods |
| **5K Users** | ~$1,500 | + Read replicas, more pods |
| **10K Users** | ~$3,000 | + Larger instances, CDN |
| **25K Users** | ~$7,000 | + Multi-AZ, Caching cluster |
| **100K Users** | ~$20,000 | + Reserved capacity, HA |

---

## 8. Scaling Checklist

### Pre-Launch (10K Users Readiness)

- [ ] **Database**
  - [ ] Add 2 read replicas
  - [ ] Configure read/write splitting in application
  - [ ] Test failover procedure
  - [ ] Verify backup/restore procedure
  
- [ ] **Application**
  - [ ] Configure Horizontal Pod Autoscaler
  - [ ] Increase connection pool sizes
  - [ ] Deploy across multiple AZs
  - [ ] Implement circuit breakers
  
- [ ] **Caching**
  - [ ] Enable Redis cluster mode
  - [ ] Configure persistence (AOF)
  - [ ] Add replica for HA
  
- [ ] **Network**
  - [ ] Enable CDN for static assets
  - [ ] Configure WAF rules
  - [ ] Enable DDoS protection
  
- [ ] **Monitoring**
  - [ ] Add capacity alerts
  - [ ] Dashboard for scaling metrics
  - [ ] Auto-scaling notifications

---

*Document Version: 1.0 | Last Updated: January 2026*
