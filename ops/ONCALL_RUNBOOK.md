# On-Call & Incident Response Runbook

**Teleport B2B Import-Export Marketplace**

**Version:** 1.0  
**Last Updated:** January 20, 2026

---

## 1. On-Call Model

### 1.1 Rotation Structure

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         ON-CALL ROTATION                                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  PRIMARY ON-CALL                    SECONDARY ON-CALL                       │
│  ┌─────────────────────────┐        ┌─────────────────────────┐            │
│  │  Week 1: Engineer A     │        │  Week 1: Engineer B     │            │
│  │  Week 2: Engineer B     │        │  Week 2: Engineer C     │            │
│  │  Week 3: Engineer C     │        │  Week 3: Engineer D     │            │
│  │  Week 4: Engineer D     │        │  Week 4: Engineer A     │            │
│  └─────────────────────────┘        └─────────────────────────┘            │
│                                                                             │
│  ESCALATION MANAGERS                SECURITY ON-CALL                        │
│  ┌─────────────────────────┐        ┌─────────────────────────┐            │
│  │  Rotation: 2 weeks      │        │  Rotation: 1 week       │            │
│  │  - Engineering Manager  │        │  - Security Engineer    │            │
│  │  - Tech Lead           │        │  - Backup: Eng Manager   │            │
│  └─────────────────────────┘        └─────────────────────────┘            │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 On-Call Responsibilities

**Primary On-Call:**
- Acknowledge all alerts within SLA
- Triage and resolve P1/P2 incidents
- Escalate when necessary
- Update status page
- Write incident reports

**Secondary On-Call:**
- Backup for primary when unavailable
- Assist with complex incidents
- Handle overflow during high-incident periods

**Security On-Call:**
- Respond to security-specific alerts
- Investigate suspicious activity
- Coordinate with primary on security incidents

### 1.3 Coverage Hours

| Region | Primary Hours | Secondary Coverage |
|--------|---------------|-------------------|
| Europe | 09:00-18:00 CET | 18:00-09:00 (pager) |
| Follow the Sun | 24/7 | Handoff at shift change |

### 1.4 Handoff Procedure

At each shift change:
1. Review open incidents and ongoing issues
2. Check recent alerts (last 4 hours)
3. Update handoff document
4. Confirm contact details are current
5. Test pager/phone connectivity

---

## 2. Alert Response Matrix

### 2.1 Priority Levels

| Priority | Severity | Response Time | Resolution Time | Escalation | Communication |
|----------|----------|---------------|-----------------|------------|---------------|
| **P1** | Critical | 5 minutes | 1 hour | Immediate | Status page, Customers |
| **P2** | High | 30 minutes | 4 hours | 30 min if no progress | Status page if prolonged |
| **P3** | Medium | 4 hours | 24 hours | 4 hours if no progress | Internal only |
| **P4** | Low | 24 hours | 1 week | None | Ticket only |

### 2.2 Escalation Matrix

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           ESCALATION PATH                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  Level 1: Primary On-Call                                                   │
│     │                                                                       │
│     │ (15 min no response OR needs help)                                    │
│     ▼                                                                       │
│  Level 2: Secondary On-Call                                                 │
│     │                                                                       │
│     │ (30 min no resolution for P1 OR 1 hour for P2)                       │
│     ▼                                                                       │
│  Level 3: Engineering Manager                                               │
│     │                                                                       │
│     │ (1 hour no resolution for P1 OR customer impact)                     │
│     ▼                                                                       │
│  Level 4: VP Engineering / CTO                                              │
│     │                                                                       │
│     │ (Security incident OR data breach OR major outage)                   │
│     ▼                                                                       │
│  Level 5: CEO + Legal + Compliance                                          │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.3 Contact Directory

| Role | Name | Primary | Secondary | Hours |
|------|------|---------|-----------|-------|
| On-Call Primary | Rotation | PagerDuty | Phone | 24/7 |
| On-Call Secondary | Rotation | PagerDuty | Phone | 24/7 |
| Engineering Manager | [Name] | [Phone] | Slack | 24/7 |
| VP Engineering | [Name] | [Phone] | Email | 24/7 |
| Security Lead | [Name] | [Phone] | PagerDuty | 24/7 |
| CTO | [Name] | [Phone] | Email | 24/7 |
| Legal Counsel | [Firm] | [Phone] | Email | Business hours |

---

## 3. Incident Response Procedures

### 3.1 Incident Lifecycle

```
┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
│ DETECT  │───▶│ TRIAGE  │───▶│ RESPOND │───▶│ RESOLVE │───▶│ REVIEW  │
│         │    │         │    │         │    │         │    │         │
│ - Alert │    │ - Assess│    │ - Action│    │ - Fix   │    │ - PIR   │
│ - Report│    │ - Assign│    │ - Comm  │    │ - Verify│    │ - Learn │
│ - Hunt  │    │ - Page  │    │ - Update│    │ - Close │    │ - Share │
└─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
```

### 3.2 P1 Incident Playbook

**Initial Response (0-5 minutes):**
1. Acknowledge alert in PagerDuty
2. Join incident Slack channel: `#incident-response`
3. Declare incident: `/incident declare P1 - [Brief Description]`
4. Assign Incident Commander (IC) role

**Triage (5-15 minutes):**
1. Assess scope and impact
2. Identify affected systems
3. Page additional team members if needed
4. Begin customer communication

**Communication Template (Status Page):**
```
Title: Service Degradation - [Component]
Status: Investigating

We are currently investigating an issue affecting [description].
Impact: [Affected functionality]
Started: [Time UTC]

We will provide updates every 30 minutes.
```

**Resolution:**
1. Implement fix or workaround
2. Verify fix in production
3. Monitor for regression
4. Update status page to resolved
5. Schedule post-incident review

### 3.3 Security Incident Playbook

**For security incidents (brute force, unauthorized access, data breach):**

**Immediate (0-5 minutes):**
1. Acknowledge alert
2. Page Security On-Call
3. **DO NOT** modify evidence without documenting
4. Capture initial observations

**Containment (5-30 minutes):**
1. Isolate affected systems if necessary
2. Block malicious IPs (with approval)
3. Revoke compromised credentials
4. Preserve logs and evidence

**Assessment:**
1. Determine scope of access/breach
2. Identify affected data/users
3. Timeline reconstruction
4. Root cause identification

**Notification (if data breach):**
1. Notify DPO/Legal within 1 hour
2. Prepare supervisory authority notification (72-hour deadline)
3. Prepare affected user notification if required
4. Document all actions

### 3.4 Payment System Incident Playbook

**For payment failures or Stripe issues:**

1. **Check Stripe Status:** https://status.stripe.com
2. **Check Webhook Health:**
   ```bash
   kubectl logs -l app=teleport-api --tail=100 | grep "webhook"
   ```
3. **Review Failed Payments:**
   - Log into Stripe Dashboard
   - Check for patterns (card type, region, etc.)
4. **If Stripe Outage:**
   - Update status page
   - Enable queue for retry
   - Notify affected customers
5. **If Our Issue:**
   - Review application logs
   - Check database connectivity
   - Roll back recent changes if applicable

---

## 4. Common Runbook Procedures

### 4.1 Application Restart

```bash
# Kubernetes deployment restart
kubectl rollout restart deployment/teleport-api -n production

# Verify rollout
kubectl rollout status deployment/teleport-api -n production

# Check pod health
kubectl get pods -n production -l app=teleport-api
```

### 4.2 Database Connection Issues

```bash
# Check connection count
kubectl exec -it $(kubectl get pod -l app=teleport-api -o jsonpath='{.items[0].metadata.name}') -- \
  curl -s localhost:8080/actuator/metrics/hikaricp.connections.active

# Verify database connectivity
kubectl exec -it $(kubectl get pod -l app=teleport-api -o jsonpath='{.items[0].metadata.name}') -- \
  nc -zv mysql-primary 3306

# Check for slow queries (in MySQL)
SHOW PROCESSLIST;
SHOW FULL PROCESSLIST WHERE TIME > 10;
```

### 4.3 Rate Limiting Adjustment

```bash
# Temporarily increase rate limits (requires restart)
kubectl set env deployment/teleport-api \
  SECURITY_RATE_LIMIT_REQUESTS_PER_MINUTE=120 \
  -n production

# Verify change
kubectl rollout status deployment/teleport-api -n production
```

### 4.4 Emergency Feature Disable

```bash
# Disable feature via feature flag
curl -X POST "https://api.teleport.io/internal/feature-flags" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json" \
  -d '{"flag": "payments.enabled", "value": false}'
```

### 4.5 Log Investigation

```bash
# Search for errors in last hour (Datadog)
# Use Datadog Log Explorer with query:
# service:teleport-api status:error @timestamp:[now-1h TO now]

# Kubernetes logs
kubectl logs -l app=teleport-api --since=1h | grep -i error

# Specific user investigation
kubectl logs -l app=teleport-api --since=1h | grep "userId:12345"
```

### 4.6 Rollback Deployment

```bash
# List revision history
kubectl rollout history deployment/teleport-api -n production

# Rollback to previous version
kubectl rollout undo deployment/teleport-api -n production

# Rollback to specific revision
kubectl rollout undo deployment/teleport-api --to-revision=42 -n production

# Verify rollback
kubectl rollout status deployment/teleport-api -n production
```

---

## 5. Post-Incident Process

### 5.1 Post-Incident Review (PIR)

**Timeline:**
- P1: PIR within 48 hours
- P2: PIR within 1 week
- P3: PIR within 2 weeks

**PIR Template:**

```markdown
# Post-Incident Review: [Incident Title]

## Summary
- **Date:** [Date]
- **Duration:** [Start - End]
- **Severity:** P[1/2/3]
- **Impact:** [Customer impact description]
- **Author:** [Name]

## Timeline
| Time (UTC) | Event |
|------------|-------|
| HH:MM | Alert triggered |
| HH:MM | On-call acknowledged |
| HH:MM | Root cause identified |
| HH:MM | Fix deployed |
| HH:MM | Incident resolved |

## Root Cause
[Detailed explanation of what went wrong]

## Impact
- Users affected: [Number]
- Duration of impact: [Time]
- Revenue impact: [If applicable]
- SLA impact: [Error budget consumed]

## What Went Well
- [List of things that worked]

## What Could Be Improved
- [List of things that didn't work]

## Action Items
| Action | Owner | Due Date | Status |
|--------|-------|----------|--------|
| [Action] | [Name] | [Date] | Open |

## Lessons Learned
[Key takeaways for the team]
```

### 5.2 Action Item Tracking

All PIR action items are tracked in:
- Engineering issue tracker (Jira/Linear)
- Tagged with `incident-follow-up`
- Reviewed weekly in team meetings

---

## 6. Communication Templates

### 6.1 Customer Notification (Major Incident)

**Subject:** Service Notification - [Brief Description]

```
Dear Customer,

We are writing to inform you of a service incident that may have affected 
your use of Teleport.

**What happened:**
[Clear description of the issue]

**Impact:**
[What functionality was affected and for how long]

**Resolution:**
[What we did to fix it]

**Prevention:**
[What we're doing to prevent recurrence]

If you have any questions or concerns, please contact our support team at 
support@teleport.io.

We apologize for any inconvenience caused.

Best regards,
The Teleport Team
```

### 6.2 Data Breach Notification (GDPR Compliant)

**Subject:** Important Security Notice

```
Dear [Name],

We are writing to inform you of a security incident that may have involved 
your personal data.

**What happened:**
[Description of the incident]

**What data was involved:**
[Categories of personal data]

**What we've done:**
[Immediate steps taken]

**What you can do:**
- Change your password at: [link]
- Enable two-factor authentication
- Monitor for suspicious activity

**Contact us:**
- Data Protection Officer: dpo@teleport.io
- Support: support@teleport.io

We take your privacy seriously and are taking all steps to prevent future 
incidents.

Sincerely,
The Teleport Team
```

---

## 7. Tools and Access

### 7.1 Required Access for On-Call

| Tool | Purpose | Access Level |
|------|---------|--------------|
| PagerDuty | Alerts | Responder |
| Datadog | Monitoring | Read + Dashboard |
| Kubernetes | Cluster access | Operator |
| AWS/GCP Console | Infrastructure | Operator |
| Stripe Dashboard | Payments | Read |
| GitHub | Code access | Read |
| Status Page | Customer comms | Editor |

### 7.2 Key URLs

| System | URL |
|--------|-----|
| Datadog Dashboards | https://app.datadoghq.eu/dashboard |
| PagerDuty | https://teleport.pagerduty.com |
| Status Page | https://status.teleport.io/admin |
| Kubernetes Dashboard | https://k8s.teleport.internal |
| Stripe Dashboard | https://dashboard.stripe.com |
| Runbooks | https://runbooks.teleport.io |

---

*Document Version: 1.0 | Last Updated: January 2026*
