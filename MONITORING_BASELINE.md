# MONITORING & ALERTING BASELINE
## Controlled GA - Minimal Viable Monitoring

**Version:** 1.0  
**Effective Date:** January 19, 2026  
**Owner:** SRE Lead  
**Review:** Weekly during Controlled GA

---

## 1. MONITORING PHILOSOPHY (CONTROLLED GA)

**Approach:** Manual monitoring with automated alerts for critical failures

**Coverage:**
- ✅ Application health (uptime, errors)
- ✅ Security events (unauthorized access, suspicious activity)
- ✅ Business metrics (transactions, user activity)
- ⚠️ Performance metrics (basic CPU/memory)
- ❌ Advanced APM (post-GA)

---

## 2. CRITICAL ALERTS (IMMEDIATE RESPONSE)

### 2.1 Application Health

| Alert | Threshold | Action | Owner |
|-------|-----------|--------|-------|
| **Application Down** | Health check fails 3x in 5 min | Page on-call engineer | SRE |
| **Error Rate Spike** | >5% of requests fail | Investigate immediately | SRE |
| **Database Connection Failure** | Cannot connect to DB | Page on-call + CTO | SRE |
| **Redis Connection Failure** | Cannot connect to Redis | Investigate within 15 min | SRE |

**Alert Channels:**
- PagerDuty (if configured) OR
- SMS to on-call engineer
- Slack #incidents channel
- Email to sre@tradehub.com

### 2.2 Security Events

| Alert | Threshold | Action | Owner |
|-------|-----------|--------|-------|
| **Failed Login Spike** | >50 failed logins in 5 min | Investigate for brute force | Security |
| **Admin Access** | Any admin login | Log and notify | Security |
| **Kill Switch Activated** | Feature flag kill switch = true | Notify CTO immediately | SRE |
| **Sanctions Match** | Positive sanctions screening | Freeze account, notify AML Officer | Compliance |
| **Audit Log Tampering** | Hash chain verification fails | CRITICAL - Investigate immediately | Security |

**Alert Channels:**
- Email to security@tradehub.com
- Slack #security-alerts
- SMS to CISO (for critical events)

### 2.3 Business Metrics

| Alert | Threshold | Action | Owner |
|-------|-----------|--------|-------|
| **Transaction Failure Rate** | >10% of payments fail | Investigate payment gateway | Product |
| **High-Value Transaction** | Single transaction >$10,000 | Manual review required | Compliance |
| **Company Limit Reached** | 100 companies onboarded | STOP onboarding, notify CEO | Product |
| **Escrow Release Failure** | Escrow release fails | Investigate immediately | Product |

**Alert Channels:**
- Email to product@tradehub.com
- Slack #business-alerts

---

## 3. PERFORMANCE THRESHOLDS (WARNING LEVEL)

### 3.1 System Resources

| Metric | Warning | Critical | Action |
|--------|---------|----------|--------|
| **CPU Usage** | >70% for 10 min | >90% for 5 min | Scale up instances |
| **Memory Usage** | >80% | >95% | Restart application |
| **Disk Usage** | >80% | >90% | Clean logs, expand storage |
| **Database Connections** | >15/20 used | >18/20 used | Investigate connection leaks |

**Monitoring Tool:** AWS CloudWatch (basic metrics)

**Alert Channels:**
- Email to sre@tradehub.com
- Slack #infrastructure

### 3.2 Application Performance

| Metric | Warning | Critical | Action |
|--------|---------|----------|--------|
| **API Response Time (p95)** | >500ms | >1000ms | Investigate slow queries |
| **Database Query Time (p95)** | >100ms | >500ms | Optimize queries |
| **Request Queue Depth** | >100 | >500 | Scale application |

**Monitoring:** Spring Boot Actuator `/actuator/metrics`

---

## 4. BUSINESS CAPACITY LIMITS

### 4.1 Controlled GA Limits

| Limit | Threshold | Action When Reached |
|-------|-----------|---------------------|
| **Total Companies** | 100 | STOP onboarding, notify CEO |
| **Active RFQs** | 500 | Warn users, consider limit increase |
| **Daily Transactions** | 200 | Monitor for abuse |
| **Total Transaction Volume** | $1M/day | Manual review of large transactions |

**Enforcement:** Application-level checks + manual monitoring

### 4.2 Degradation Rules

**When CPU >80%:**
- Disable non-essential features (recommendations, analytics)
- Reduce WebSocket connections
- Increase cache TTL

**When DB Connections >15:**
- Reduce connection pool timeout
- Disable background jobs temporarily
- Alert SRE team

**When Error Rate >5%:**
- Activate kill switch if >10%
- Notify all stakeholders
- Investigate root cause

---

## 5. HEALTH CHECK ENDPOINTS

### 5.1 Application Health

**Endpoint:** `GET /actuator/health`

**Expected Response:**
```json
{
  "status": "UP",
  "components": {
    "db": {"status": "UP"},
    "redis": {"status": "UP"},
    "diskSpace": {"status": "UP"}
  }
}
```

**Monitoring Frequency:** Every 60 seconds

**Failure Action:** Alert if 3 consecutive failures

### 5.2 Database Health

**Check:** Connection test + simple query

**Query:** `SELECT 1`

**Timeout:** 5 seconds

**Failure Action:** Page on-call engineer

### 5.3 External Dependencies

| Service | Health Check | Timeout | Failure Action |
|---------|--------------|---------|----------------|
| **Stripe** | API ping | 10s | Log error, retry |
| **AWS S3** | Bucket access | 10s | Log error, use local fallback |
| **Redis** | PING command | 5s | Log error, disable cache |

---

## 6. LOGGING REQUIREMENTS

### 6.1 Application Logs

**Location:** `/var/log/tradehub/application.log`

**Format:** JSON (structured logging)

**Retention:** 30 days (local), 90 days (S3)

**Log Levels:**
- **ERROR:** All errors (exceptions, failures)
- **WARN:** Warnings (rate limit exceeded, slow queries)
- **INFO:** Business events (user login, transaction created)
- **DEBUG:** Disabled in production

**Required Fields:**
```json
{
  "timestamp": "2026-01-19T14:34:57Z",
  "level": "INFO",
  "logger": "com.tradehub.marketplace.service.RFQService",
  "message": "RFQ created",
  "userId": 123,
  "rfqId": 456,
  "requestId": "abc-123-def"
}
```

### 6.2 Audit Logs

**Location:** Database table `audit_logs`

**Retention:** 7 years (regulatory requirement)

**Events Logged:**
- All admin actions
- KYC/KYB decisions
- Escrow releases
- Feature flag changes
- Sanctions screening results
- User deletions
- Data exports

**Verification:** Daily hash chain verification

### 6.3 Security Logs

**Events:**
- Failed login attempts
- Unauthorized access attempts
- Admin logins
- Password resets
- MFA events
- API key usage

**Retention:** 1 year

**Review:** Weekly security review

---

## 7. MANUAL MONITORING PROCEDURES

### 7.1 Daily Checks (9 AM UTC)

**SRE Team:**
- [ ] Check application health dashboard
- [ ] Review error logs (last 24 hours)
- [ ] Verify backup completion
- [ ] Check disk space
- [ ] Review security alerts

**Time Required:** 15 minutes

### 7.2 Weekly Checks (Monday 10 AM UTC)

**SRE + Security Team:**
- [ ] Review audit log integrity (hash chain verification)
- [ ] Analyze failed login patterns
- [ ] Review high-value transactions
- [ ] Check capacity metrics (companies, transactions)
- [ ] Review incident log

**Time Required:** 30 minutes

### 7.3 Monthly Checks (1st of month)

**SRE + Security + Compliance:**
- [ ] Review all alerts and incidents
- [ ] Analyze performance trends
- [ ] Review capacity planning
- [ ] Update monitoring thresholds
- [ ] Compliance review (AML, GDPR)

**Time Required:** 2 hours

---

## 8. INCIDENT ESCALATION

### 8.1 Severity Levels

| Severity | Definition | Response Time | Escalation |
|----------|------------|---------------|------------|
| **P1 - Critical** | Service down, data breach | <15 min | CTO + CISO |
| **P2 - High** | Degraded service, security event | <30 min | SRE Lead |
| **P3 - Medium** | Performance issue, minor bug | <2 hours | On-call engineer |
| **P4 - Low** | Cosmetic issue, feature request | <24 hours | Product team |

### 8.2 On-Call Rotation

**Schedule:** 24/7 coverage

**Primary On-Call:** Senior SRE Engineer  
**Secondary On-Call:** SRE Lead  
**Escalation:** CTO

**Contact Methods:**
1. PagerDuty (if configured)
2. SMS to on-call phone
3. Phone call if no response in 5 minutes

---

## 9. DASHBOARD & VISUALIZATION

### 9.1 Minimal Dashboard (Controlled GA)

**Tool:** AWS CloudWatch Dashboard OR Grafana (if available)

**Panels:**
1. **Application Health** - Uptime, error rate
2. **System Resources** - CPU, memory, disk
3. **Database** - Connections, query time
4. **Business Metrics** - Companies, transactions, RFQs
5. **Security** - Failed logins, admin actions

**Access:** https://cloudwatch.amazonaws.com/dashboard/tradehub-prod

### 9.2 Key Metrics

**Availability:**
- Target: 99.5% uptime (Controlled GA)
- Measurement: Health check success rate

**Performance:**
- Target: p95 response time <500ms
- Measurement: API response time

**Error Rate:**
- Target: <1% of requests
- Measurement: 5xx errors / total requests

**Security:**
- Target: Zero unauthorized access
- Measurement: Security event count

---

## 10. ALERT CONFIGURATION

### 10.1 CloudWatch Alarms

**Application Down:**
```bash
aws cloudwatch put-metric-alarm \
  --alarm-name tradehub-app-down \
  --alarm-description "Application health check failed" \
  --metric-name HealthCheckStatus \
  --namespace AWS/ELB \
  --statistic Average \
  --period 300 \
  --threshold 1 \
  --comparison-operator LessThanThreshold \
  --evaluation-periods 3 \
  --alarm-actions arn:aws:sns:us-east-1:123456789:tradehub-critical
```

**High CPU:**
```bash
aws cloudwatch put-metric-alarm \
  --alarm-name tradehub-high-cpu \
  --metric-name CPUUtilization \
  --namespace AWS/EC2 \
  --statistic Average \
  --period 600 \
  --threshold 80 \
  --comparison-operator GreaterThanThreshold \
  --evaluation-periods 2 \
  --alarm-actions arn:aws:sns:us-east-1:123456789:tradehub-warning
```

**Database Connections:**
```bash
aws cloudwatch put-metric-alarm \
  --alarm-name tradehub-db-connections \
  --metric-name DatabaseConnections \
  --namespace AWS/RDS \
  --statistic Average \
  --period 300 \
  --threshold 15 \
  --comparison-operator GreaterThanThreshold \
  --evaluation-periods 2 \
  --alarm-actions arn:aws:sns:us-east-1:123456789:tradehub-warning
```

### 10.2 Application-Level Alerts

**Implementation:** Spring Boot Actuator + Custom Metrics

**Example - Transaction Failure Rate:**
```java
@Scheduled(fixedRate = 300000) // Every 5 minutes
public void checkTransactionFailureRate() {
    double failureRate = calculateFailureRate();
    if (failureRate > 0.10) { // 10%
        alertService.sendCriticalAlert(
            "Transaction failure rate: " + failureRate * 100 + "%"
        );
    }
}
```

---

## 11. RUNBOOK REFERENCES

**For detailed procedures, see:**
- `INCIDENT_RESPONSE_PLAYBOOK.md` - Security incidents
- `DR_RUNBOOK.md` - Disaster recovery
- `DEPLOYMENT_RUNBOOK.md` - Deployment procedures

---

## 12. POST-GA MONITORING ENHANCEMENTS

**30 Days:**
- [ ] Configure DataDog/New Relic APM
- [ ] Set up distributed tracing
- [ ] Create custom dashboards
- [ ] Implement anomaly detection

**60 Days:**
- [ ] SIEM integration (Splunk/ELK)
- [ ] Advanced alerting rules
- [ ] Automated remediation
- [ ] Performance profiling

**90 Days:**
- [ ] Full observability stack
- [ ] Machine learning anomaly detection
- [ ] Predictive scaling
- [ ] Chaos engineering

---

## VALIDATION CHECKLIST

**Before GA Launch:**
- [ ] Health check endpoint tested
- [ ] CloudWatch alarms configured
- [ ] On-call rotation established
- [ ] Alert channels tested (send test alert)
- [ ] Dashboard accessible
- [ ] Logging verified (check log files)
- [ ] Audit log verification working
- [ ] Manual monitoring procedures documented
- [ ] Incident escalation tested

**Status:** ⬜ PENDING VERIFICATION

---

**Owner:** SRE Lead  
**Last Updated:** January 19, 2026  
**Next Review:** Weekly during Controlled GA

---

**END OF MONITORING BASELINE**
