# Cloud Cost Projection & Optimization
## TradeHub B2B Marketplace

## 1. Cost Model Overview

This document provides estimated cloud costs for AWS deployment at different traffic scales. Costs are calculated based on on-demand pricing (Reserved Instances can reduce costs by 30-60%).

## 2. Traffic Tier Definitions

| Tier | Monthly Active Users | Daily API Requests | Concurrent Users |
|------|---------------------|-------------------|------------------|
| **MVP** | 1,000 | 100,000 | 100 |
| **Growth** | 10,000 | 1,000,000 | 1,000 |
| **Scale** | 100,000 | 10,000,000 | 10,000 |
| **Enterprise** | 1,000,000 | 100,000,000 | 50,000 |

## 3. Infrastructure Cost Breakdown (AWS)

### 3.1 MVP Phase (~$500-800/month)

| Component | Specification | Monthly Cost |
|-----------|--------------|--------------|
| **Compute (EC2)** | 2x t3.medium (2 vCPU, 4GB) | $60 |
| **Database (RDS MySQL)** | db.t3.medium (2 vCPU, 4GB) | $70 |
| **Cache (ElastiCache)** | cache.t3.micro | $25 |
| **Load Balancer (ALB)** | Basic | $20 |
| **Storage (S3)** | 100 GB | $5 |
| **Data Transfer** | 100 GB outbound | $10 |
| **CloudWatch** | Basic monitoring | $10 |
| **Secrets Manager** | 5 secrets | $5 |
| **Total** | | **~$205** |
| **+ 20% Buffer** | | **~$250** |

### 3.2 Growth Phase (~$2,000-3,500/month)

| Component | Specification | Monthly Cost |
|-----------|--------------|--------------|
| **Compute (EC2)** | 3-5x t3.large (2 vCPU, 8GB) + ASG | $200-350 |
| **Database (RDS MySQL)** | db.r5.large (2 vCPU, 16GB) + Read Replica | $400 |
| **Cache (ElastiCache)** | cache.r5.large (2 nodes) | $200 |
| **Load Balancer (ALB)** | Standard throughput | $50 |
| **Storage (S3)** | 500 GB + Intelligent Tiering | $20 |
| **Data Transfer** | 500 GB outbound | $45 |
| **CloudWatch** | Enhanced + Alarms | $50 |
| **WAF** | Basic rules | $30 |
| **Total** | | **~$995-1,145** |
| **+ 20% Buffer** | | **~$1,200-1,400** |

### 3.3 Scale Phase (~$8,000-15,000/month)

| Component | Specification | Monthly Cost |
|-----------|--------------|--------------|
| **Compute (EC2)** | 5-15x c5.xlarge (4 vCPU, 8GB) + ASG | $800-2,400 |
| **Database (RDS MySQL)** | db.r5.2xlarge + 2 Read Replicas | $1,800 |
| **Cache (ElastiCache)** | cache.r5.xlarge (3 nodes, cluster) | $700 |
| **Load Balancer (ALB)** | High throughput | $150 |
| **Storage (S3)** | 2 TB + Lifecycle policies | $50 |
| **Data Transfer** | 2 TB outbound | $180 |
| **CloudWatch** | Full observability | $150 |
| **WAF + Shield** | Standard protection | $100 |
| **CloudFront CDN** | 1 TB | $100 |
| **Total** | | **~$4,030-5,630** |
| **+ 20% Buffer** | | **~$4,800-6,750** |

### 3.4 Enterprise Phase (~$30,000-60,000/month)

| Component | Specification | Monthly Cost |
|-----------|--------------|--------------|
| **Compute (EC2/EKS)** | 10-30x c5.2xlarge + Spot instances | $3,000-9,000 |
| **Database (Aurora MySQL)** | db.r5.4xlarge + Multi-AZ + 5 Readers | $8,000 |
| **Cache (ElastiCache)** | cache.r5.2xlarge (6 nodes, sharded) | $2,500 |
| **Load Balancer (ALB)** | Multiple regional | $500 |
| **Storage (S3)** | 10 TB + Glacier archive | $250 |
| **Data Transfer** | 10 TB outbound | $900 |
| **CloudWatch + X-Ray** | Full APM | $500 |
| **WAF + Shield Advanced** | DDoS protection | $3,500 |
| **CloudFront CDN** | 10 TB + custom origins | $1,000 |
| **Elasticsearch** | 3-node cluster | $1,500 |
| **Total** | | **~$21,650-27,650** |
| **+ 20% Buffer** | | **~$26,000-33,000** |

## 4. Cost Optimization Strategies

### 4.1 Immediate Savings (20-40%)

| Strategy | Estimated Savings | Effort |
|----------|------------------|--------|
| **Reserved Instances (1-yr)** | 30-40% on EC2/RDS | Low |
| **Spot Instances for non-critical** | 60-70% on batch jobs | Medium |
| **S3 Intelligent Tiering** | 20-30% on storage | Low |
| **Right-sizing instances** | 10-30% overall | Medium |

### 4.2 Architecture Optimizations

| Strategy | Benefit | Implementation |
|----------|---------|----------------|
| **Aggressive Caching** | Reduce DB load by 60% | Redis with 15-min TTL |
| **CDN for Static Assets** | Reduce origin requests 80% | CloudFront |
| **Connection Pooling** | Reduce DB connections 50% | HikariCP optimized |
| **Async Processing** | Reduce compute by 30% | SQS + Lambda |
| **Database Read Replicas** | Handle 3x read traffic | Aurora auto-scaling |

### 4.3 Cost Monitoring

```
Monthly Budget Alerts:
├── 50% threshold → Email notification
├── 80% threshold → Slack + Email
├── 100% threshold → PagerDuty + Auto-scale review
└── 120% threshold → Emergency cost review meeting
```

## 5. Cost vs. Performance Trade-offs

### 5.1 Decision Matrix

| Scenario | Low Cost | Balanced | High Performance |
|----------|----------|----------|------------------|
| **Compute** | t3.medium | c5.large | c5.2xlarge |
| **Database** | RDS Single-AZ | RDS Multi-AZ | Aurora Serverless |
| **Cache** | ElastiCache Single | ElastiCache Cluster | Redis Enterprise |
| **p95 Latency** | 1-2s | 500ms-1s | <300ms |
| **Availability** | 99% | 99.9% | 99.99% |
| **Monthly Cost** | $500 | $3,000 | $15,000+ |

### 5.2 Recommended Approach by Phase

| Phase | Recommendation |
|-------|---------------|
| **MVP** | Low Cost - Validate product-market fit |
| **Growth** | Balanced - Optimize for reliability |
| **Scale** | Balanced → High Performance transition |
| **Enterprise** | High Performance - SLA commitments |

## 6. Multi-Region Considerations

| Region Strategy | Cost Multiplier | Use Case |
|-----------------|-----------------|----------|
| Single Region | 1.0x | MVP, single market |
| Active-Passive DR | 1.3x | Business continuity |
| Active-Active Multi-Region | 2.0-2.5x | Global users, <100ms latency |

## 7. Cost Projection Summary

```
┌─────────────┬──────────────┬──────────────┬──────────────┐
│ Traffic     │ On-Demand    │ Reserved     │ Optimized    │
│ Tier        │ (Monthly)    │ (Monthly)    │ (Monthly)    │
├─────────────┼──────────────┼──────────────┼──────────────┤
│ MVP         │ $250         │ $175         │ $150         │
│ Growth      │ $1,400       │ $980         │ $800         │
│ Scale       │ $6,750       │ $4,725       │ $4,000       │
│ Enterprise  │ $33,000      │ $23,100      │ $20,000      │
└─────────────┴──────────────┴──────────────┴──────────────┘

Annual Projection:
- MVP → Growth (Year 1): ~$10,000-15,000
- Growth → Scale (Year 2): ~$50,000-80,000
- Scale → Enterprise (Year 3+): ~$250,000-400,000
```

---
*Costs are estimates based on AWS us-east-1 pricing as of 2026-01. Actual costs may vary.*
*Document Version: 1.0 | Last Updated: 2026-01-04*
