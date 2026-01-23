# Monitoring & Alerting Architecture

**Teleport B2B Import-Export Marketplace**

**Version:** 1.0  
**Last Updated:** January 20, 2026

---

## 1. Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              METRICS COLLECTION                                 │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐                 │
│  │   Application   │  │   Application   │  │   Application   │                 │
│  │   Instance 1    │  │   Instance 2    │  │   Instance N    │                 │
│  └────────┬────────┘  └────────┬────────┘  └────────┬────────┘                 │
│           │                    │                    │                           │
│           │    Micrometer / OpenTelemetry Agent     │                           │
│           └────────────────────┼────────────────────┘                           │
│                                │                                                │
│                                ▼                                                │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │                       Datadog Agent (per host)                          │   │
│  │  - APM Tracing  - Custom Metrics  - Log Shipping  - Infra Metrics       │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
│                                │                                                │
└────────────────────────────────┼────────────────────────────────────────────────┘
                                 │ HTTPS (encrypted)
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           DATADOG CLOUD                                         │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐              │
│  │   APM & Traces   │  │  Infrastructure  │  │   Log Management │              │
│  │   - Latency      │  │   - CPU/Memory   │  │   - Structured   │              │
│  │   - Error rates  │  │   - Disk/Network │  │   - Searchable   │              │
│  │   - Throughput   │  │   - Containers   │  │   - Retention    │              │
│  └──────────────────┘  └──────────────────┘  └──────────────────┘              │
│           │                    │                    │                           │
│           └────────────────────┼────────────────────┘                           │
│                                │                                                │
│                                ▼                                                │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │                      DASHBOARDS & MONITORS                              │   │
│  │                                                                         │   │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │   │
│  │  │  Security   │  │   SLO/SLI   │  │  Business   │  │ Compliance  │    │   │
│  │  │  Dashboard  │  │  Dashboard  │  │  Dashboard  │  │  Dashboard  │    │   │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘    │   │
│  │                                                                         │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
│                                │                                                │
└────────────────────────────────┼────────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                            ALERTING                                             │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐              │
│  │    PagerDuty     │  │      Slack       │  │      Email       │              │
│  │    (P1/P2)       │  │    (P2/P3/P4)    │  │     (P3/P4)      │              │
│  └──────────────────┘  └──────────────────┘  └──────────────────┘              │
│                                                                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Key Metrics Definition

### 2.1 Availability & Latency (SLIs)

| Metric | Description | Target | Alert Threshold |
|--------|-------------|--------|-----------------|
| `api.availability` | % of successful responses (non-5xx) | 99.9% | < 99.5% (P1) |
| `api.latency.p50` | 50th percentile response time | < 100ms | > 200ms (P3) |
| `api.latency.p95` | 95th percentile response time | < 500ms | > 1000ms (P2) |
| `api.latency.p99` | 99th percentile response time | < 1000ms | > 2000ms (P2) |
| `healthcheck.success` | Health endpoint returns 200 | 100% | < 100% (P1) |

### 2.2 Authentication & Security

| Metric | Description | Baseline | Alert Threshold |
|--------|-------------|----------|-----------------|
| `auth.login.success` | Successful logins per minute | Varies | n/a (baseline) |
| `auth.login.failure` | Failed logins per minute | < 10/min | > 50/min (P2), > 200/min (P1) |
| `auth.lockout.count` | Account lockouts per hour | < 5/hour | > 20/hour (P2) |
| `security.unauthorized` | 403 responses per minute | < 5/min | > 30/min (P2), > 100/min (P1) |
| `security.rate_limit` | Rate limit hits per minute | < 50/min | > 500/min (P2) |
| `security.brute_force` | Brute force detections | 0 | > 0 (P2), > 5 (P1) |
| `security.suspicious_ip` | IPs blocked by fraud detection | Varies | > 10/hour (P2) |

### 2.3 Business Transactions

| Metric | Description | Baseline | Alert Threshold |
|--------|-------------|----------|-----------------|
| `rfq.created` | RFQs created per hour | Varies | -50% from baseline (P3) |
| `bid.submitted` | Bids submitted per hour | Varies | -50% from baseline (P3) |
| `payment.initiated` | Payment intents created | Varies | -50% from baseline (P2) |
| `payment.success` | Successful payments | Varies | -30% from baseline (P2) |
| `payment.failure` | Failed payments | < 5% | > 10% (P2), > 20% (P1) |
| `escrow.funded` | Escrow accounts funded | Varies | Track only |
| `escrow.released` | Milestone releases | Varies | Track only |
| `dispute.opened` | Disputes opened per day | < 1% of tx | > 5% of transactions (P2) |

### 2.4 Infrastructure

| Metric | Description | Target | Alert Threshold |
|--------|-------------|--------|-----------------|
| `cpu.utilization` | CPU usage % | < 70% | > 80% (P3), > 90% (P2) |
| `memory.utilization` | Memory usage % | < 75% | > 85% (P3), > 95% (P2) |
| `disk.utilization` | Disk usage % | < 70% | > 80% (P3), > 90% (P2) |
| `db.connections.active` | Active DB connections | < 80% pool | > 90% pool (P2) |
| `db.query.latency` | Database query time | < 50ms p95 | > 100ms (P2), > 500ms (P1) |
| `redis.connections` | Redis connection count | Varies | > 90% max (P2) |
| `redis.memory` | Redis memory usage | < 75% | > 90% (P2) |

### 2.5 Error Tracking

| Metric | Description | Target | Alert Threshold |
|--------|-------------|--------|-----------------|
| `error.5xx.rate` | 5xx errors per minute | < 0.1% | > 1% (P2), > 5% (P1) |
| `error.4xx.rate` | 4xx errors per minute | < 5% | > 15% (P3) |
| `exception.unhandled` | Unhandled exceptions | 0 | > 0 (P3), > 10/min (P2) |
| `error.payment_gateway` | Stripe errors | < 0.1% | > 1% (P2) |

---

## 3. Alert Definitions (Datadog YAML)

```yaml
# ============================================================
# PRIORITY 1 (P1) - CRITICAL - Immediate Response Required
# Response: 5 minutes, Resolve: 1 hour
# ============================================================

- name: "[P1] API Availability Below 99.5%"
  type: metric alert
  query: "avg(last_5m):sum:teleport.api.availability{env:production} < 0.995"
  message: |
    ## 🚨 CRITICAL: API Availability Degraded
    
    Availability is below 99.5% in the last 5 minutes.
    Current: {{value}}
    
    **Immediate Actions:**
    1. Check application health: `kubectl get pods -n teleport`
    2. Check load balancer status
    3. Review error logs in Datadog
    
    @pagerduty-teleport-critical
  options:
    thresholds:
      critical: 0.995
    notify_no_data: true
    no_data_timeframe: 5
    escalation_message: "ESCALATING: Availability still below threshold after 15 minutes"
    renotify_interval: 15

- name: "[P1] Brute Force Attack Detected"
  type: metric alert
  query: "sum(last_5m):sum:teleport.security.brute_force{env:production} > 5"
  message: |
    ## 🚨 SECURITY CRITICAL: Multiple Brute Force Attacks
    
    More than 5 brute force attacks detected in 5 minutes.
    Count: {{value}}
    
    **Immediate Actions:**
    1. Review blocked IPs in audit logs
    2. Enable enhanced rate limiting if needed
    3. Consider temporary IP blocklist updates
    4. Notify Security team
    
    @pagerduty-teleport-critical @slack-security-alerts
  options:
    thresholds:
      critical: 5
      warning: 1

- name: "[P1] Database Connection Failure"
  type: metric alert
  query: "avg(last_2m):avg:teleport.db.connections.healthy{env:production} < 1"
  message: |
    ## 🚨 CRITICAL: Database Connection Lost
    
    Application cannot connect to database.
    
    **Runbook:** https://runbooks.teleport.io/db-connection-failure
    
    @pagerduty-teleport-critical
  options:
    thresholds:
      critical: 1
    notify_no_data: true

- name: "[P1] Payment Processing Failure Rate > 20%"
  type: metric alert
  query: "avg(last_10m):sum:teleport.payment.failure{env:production} / sum:teleport.payment.total{env:production} > 0.20"
  message: |
    ## 🚨 CRITICAL: High Payment Failure Rate
    
    Payment failure rate: {{value}}%
    
    **Immediate Actions:**
    1. Check Stripe status: https://status.stripe.com
    2. Review payment error logs
    3. Prepare customer communication
    
    @pagerduty-teleport-critical @slack-payments
  options:
    thresholds:
      critical: 0.20
      warning: 0.10

# ============================================================
# PRIORITY 2 (P2) - HIGH - Response Within 30 Minutes
# Response: 30 minutes, Resolve: 4 hours
# ============================================================

- name: "[P2] High Login Failure Rate"
  type: metric alert
  query: "sum(last_5m):sum:teleport.auth.login.failure{env:production} > 50"
  message: |
    ## ⚠️ HIGH: Elevated Login Failures
    
    More than 50 login failures in 5 minutes.
    Count: {{value}}
    
    This may indicate:
    - Credential stuffing attack
    - Password change rollout issues
    - Authentication service problems
    
    @pagerduty-teleport-high @slack-security-alerts
  options:
    thresholds:
      critical: 200
      warning: 50

- name: "[P2] API Latency P95 > 1000ms"
  type: metric alert
  query: "avg(last_10m):avg:teleport.api.latency.p95{env:production} > 1000"
  message: |
    ## ⚠️ HIGH: API Latency Degraded
    
    P95 latency: {{value}}ms
    
    **Investigation:**
    1. Check APM for slow traces
    2. Review database query performance
    3. Check for resource contention
    
    @pagerduty-teleport-high
  options:
    thresholds:
      critical: 2000
      warning: 1000

- name: "[P2] Unauthorized Access Attempts Spike"
  type: metric alert
  query: "sum(last_5m):sum:teleport.security.unauthorized{env:production} > 30"
  message: |
    ## ⚠️ SECURITY: Elevated 403 Responses
    
    Unauthorized attempts: {{value}} in 5 minutes
    
    Possible IDOR or authorization bypass attempts.
    Review audit logs for patterns.
    
    @pagerduty-teleport-high @slack-security-alerts
  options:
    thresholds:
      critical: 100
      warning: 30

- name: "[P2] Database Connection Pool Exhaustion"
  type: metric alert
  query: "avg(last_5m):avg:teleport.db.connections.utilization{env:production} > 0.90"
  message: |
    ## ⚠️ HIGH: DB Connection Pool > 90%
    
    Current utilization: {{value}}%
    
    **Actions:**
    1. Check for connection leaks
    2. Review slow queries
    3. Consider scaling connections
    
    @pagerduty-teleport-high
  options:
    thresholds:
      critical: 0.95
      warning: 0.90

- name: "[P2] CPU Utilization > 90%"
  type: metric alert
  query: "avg(last_5m):avg:system.cpu.user{env:production,service:teleport-api} > 90"
  message: |
    ## ⚠️ HIGH: CPU Utilization Critical
    
    CPU: {{value}}%
    
    Consider auto-scaling or investigation.
    
    @pagerduty-teleport-high
  options:
    thresholds:
      critical: 95
      warning: 90

# ============================================================
# PRIORITY 3 (P3) - MEDIUM - Response Within 4 Hours
# Response: 4 hours, Resolve: 24 hours
# ============================================================

- name: "[P3] Error Rate Elevated"
  type: metric alert
  query: "avg(last_15m):sum:teleport.api.errors.5xx{env:production} / sum:teleport.api.requests{env:production} > 0.01"
  message: |
    ## 📊 MEDIUM: 5xx Error Rate > 1%
    
    Error rate: {{value}}%
    
    Review error logs for patterns.
    
    @slack-engineering
  options:
    thresholds:
      critical: 0.05
      warning: 0.01

- name: "[P3] Disk Space Warning"
  type: metric alert
  query: "avg(last_15m):avg:system.disk.in_use{env:production} > 0.80"
  message: |
    ## 📊 MEDIUM: Disk Space > 80%
    
    Current: {{value}}%
    
    Plan cleanup or expansion.
    
    @slack-engineering
  options:
    thresholds:
      critical: 0.90
      warning: 0.80

- name: "[P3] Unhandled Exceptions"
  type: log alert
  query: "logs(\"service:teleport-api @level:error @exception:*\").index(\"*\").rollup(\"count\").last(\"15m\") > 10"
  message: |
    ## 📊 MEDIUM: Unhandled Exceptions Detected
    
    Count: {{value}} in 15 minutes
    
    Review exception details in logs.
    
    @slack-engineering
  options:
    thresholds:
      critical: 50
      warning: 10

# ============================================================
# PRIORITY 4 (P4) - LOW - Response Next Business Day
# Response: 24 hours, Resolve: 1 week
# ============================================================

- name: "[P4] Certificate Expiry Warning"
  type: metric alert
  query: "min:teleport.ssl.days_until_expiry{env:production} < 30"
  message: |
    ## 📋 LOW: SSL Certificate Expiring Soon
    
    Days until expiry: {{value}}
    
    Schedule certificate renewal.
    
    @slack-engineering
  options:
    thresholds:
      critical: 7
      warning: 30

- name: "[P4] Audit Log Volume Anomaly"
  type: anomaly alert
  query: "avg(last_1h):sum:teleport.audit.events{env:production}.as_count()"
  message: |
    ## 📋 INFO: Unusual Audit Log Volume
    
    Volume is outside normal baseline.
    May indicate unusual activity or logging issue.
    
    @slack-engineering
  options:
    threshold_windows:
      trigger_window: "last_1h"
      recovery_window: "last_15m"
```

---

## 4. Dashboard Specifications

### 4.1 Security Operations Dashboard

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    SECURITY OPERATIONS DASHBOARD                            │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌──────────────────────────┐  ┌──────────────────────────┐                │
│  │ AUTH ATTEMPTS (Last 24h) │  │ SECURITY EVENTS (24h)    │                │
│  │ ● Success: 12,453        │  │ ● Brute Force: 3         │                │
│  │ ● Failed: 234            │  │ ● Rate Limited: 1,234    │                │
│  │ ● Lockouts: 12           │  │ ● 403 Denied: 89         │                │
│  │ [======█===] 94.2%       │  │ ● Suspicious IP: 5       │                │
│  └──────────────────────────┘  └──────────────────────────┘                │
│                                                                             │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                    LOGIN FAILURE TIMELINE                            │  │
│  │  50 ┤                                                                │  │
│  │     │                    ╭──╮                                        │  │
│  │  25 ┤                   ╭╯  ╰╮                                       │  │
│  │     │ ╭──╮╭─────────╮╭─╯    ╰──────╮                                │  │
│  │   0 ┼─╯  ╰╯         ╰╯              ╰────────                        │  │
│  │     └──────────────────────────────────────────── Time              │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                             │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                    TOP BLOCKED IPs                                   │  │
│  │  1. 203.0.113.42   │ 156 attempts │ China       │ Brute Force       │  │
│  │  2. 198.51.100.23  │ 89 attempts  │ Russia      │ Rate Limit        │  │
│  │  3. 192.0.2.100    │ 45 attempts  │ Unknown     │ Suspicious        │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                             │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                    AUDIT LOG SUMMARY                                 │  │
│  │  ● USER_CREATED: 45    ● RFQ_CREATED: 123    ● PAYMENT_SUCCESS: 89  │  │
│  │  ● LOGIN_SUCCESS: 12k  ● BID_SUBMITTED: 456  ● DOCUMENT_UPLOAD: 78  │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 4.2 SLO/SLI Dashboard

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         SLO/SLI DASHBOARD                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌──────────────────────────┐  ┌──────────────────────────┐                │
│  │ AVAILABILITY (30d)       │  │ ERROR BUDGET (30d)       │                │
│  │ Target: 99.9%            │  │ Budget: 43.2 min         │                │
│  │ Current: 99.94%          │  │ Consumed: 12.4 min       │                │
│  │ [██████████████████░░]   │  │ Remaining: 30.8 min      │                │
│  │ Status: ✅ HEALTHY       │  │ [████████░░░░░░░░░░░░]   │                │
│  └──────────────────────────┘  └──────────────────────────┘                │
│                                                                             │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                    LATENCY PERCENTILES                               │  │
│  │                                                                      │  │
│  │  P50:  45ms  [████░░░░░░░░░░░░░░░░] Target: 100ms ✅                │  │
│  │  P95: 234ms  [████████████░░░░░░░░] Target: 500ms ✅                │  │
│  │  P99: 678ms  [██████████████░░░░░░] Target: 1000ms ✅               │  │
│  │                                                                      │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                             │
│  ┌────────────────────────┐  ┌────────────────────────┐                    │
│  │ REQUESTS/MIN           │  │ ERROR RATE             │                    │
│  │        1,234           │  │        0.02%           │                    │
│  │    ▲ +12% vs avg       │  │   Target: < 0.1%  ✅   │                    │
│  └────────────────────────┘  └────────────────────────┘                    │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 5. Log Configuration

### 5.1 Structured Logging Format

```json
{
  "timestamp": "2026-01-20T23:30:00.000Z",
  "level": "INFO",
  "service": "teleport-api",
  "environment": "production",
  "traceId": "abc123def456",
  "spanId": "789ghi",
  "userId": "12345",
  "companyId": "67890",
  "action": "RFQ_CREATED",
  "resourceType": "RFQ",
  "resourceId": "111",
  "ipAddress": "192.168.1.1",
  "userAgent": "Mozilla/5.0...",
  "duration_ms": 45,
  "status": "success",
  "message": "RFQ created successfully"
}
```

### 5.2 Log Retention

| Log Type | Retention | Storage |
|----------|-----------|---------|
| Application Logs | 90 days | Datadog |
| Security Logs | 1 year | Datadog + S3 Archive |
| Audit Logs | 7 years | Database + S3 Archive |
| Infrastructure Logs | 30 days | Datadog |

### 5.3 Sensitive Data Handling

Logs are sanitized to remove:
- Passwords (replaced with `[REDACTED]`)
- Full credit card numbers (masked)
- Personal documents (references only)
- API keys and tokens

---

## 6. Integration Setup

### 6.1 Spring Boot Configuration

```yaml
# application-production.yml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  metrics:
    export:
      datadog:
        enabled: true
        api-key: ${DATADOG_API_KEY}
        application-key: ${DATADOG_APP_KEY}
        uri: https://api.datadoghq.eu
        step: 30s
    tags:
      env: production
      service: teleport-api
      version: ${APP_VERSION}

logging:
  pattern:
    level: "%5p [${spring.application.name},%X{traceId},%X{spanId}]"
```

### 6.2 Custom Metrics Registration

```java
@Component
public class TeleportMetrics {
    
    private final MeterRegistry registry;
    private final Counter authSuccessCounter;
    private final Counter authFailureCounter;
    private final Timer apiLatencyTimer;
    
    public TeleportMetrics(MeterRegistry registry) {
        this.registry = registry;
        
        this.authSuccessCounter = Counter.builder("teleport.auth.login.success")
            .description("Successful login attempts")
            .tag("env", "production")
            .register(registry);
            
        this.authFailureCounter = Counter.builder("teleport.auth.login.failure")
            .description("Failed login attempts")
            .tag("env", "production")
            .register(registry);
            
        this.apiLatencyTimer = Timer.builder("teleport.api.latency")
            .description("API response latency")
            .publishPercentiles(0.5, 0.95, 0.99)
            .register(registry);
    }
    
    public void recordLoginSuccess() { authSuccessCounter.increment(); }
    public void recordLoginFailure() { authFailureCounter.increment(); }
    public Timer.Sample startTimer() { return Timer.start(registry); }
}
```

---

*Document Version: 1.0 | Last Updated: January 2026*
