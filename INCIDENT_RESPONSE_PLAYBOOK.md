# 🚨 INCIDENT RESPONSE PLAYBOOK
## B2B Import-Export Marketplace Platform

**Classification:** CONFIDENTIAL - INTERNAL USE ONLY  
**Version:** 1.0  
**Last Updated:** January 15, 2026  
**Owner:** Chief Information Security Officer (CISO)

**Compliance Alignment:**
- ISO/IEC 27001:2022 - Clause 5.24, 5.25, 5.26
- NIST SP 800-61 Rev. 2 (Computer Security Incident Handling Guide)
- GDPR Article 33 (Breach Notification)
- PCI DSS Requirement 12.10

---

## TABLE OF CONTENTS

1. [Incident Response Team](#1-incident-response-team)
2. [Incident Classification](#2-incident-classification)
3. [Response Phases](#3-response-phases)
4. [Scenario-Specific Playbooks](#4-scenario-specific-playbooks)
5. [Communication Protocols](#5-communication-protocols)
6. [Post-Incident Review](#6-post-incident-review)

---

## 1. INCIDENT RESPONSE TEAM

### 1.1 Core Team

| Role | Responsibility | Contact | Backup |
|------|---------------|---------|--------|
| **Incident Commander** | Overall coordination | CTO | VP Engineering |
| **Security Lead** | Security analysis & containment | CISO | Security Architect |
| **Technical Lead** | System remediation | Lead Engineer | Senior Engineer |
| **Legal Counsel** | Legal compliance & notifications | General Counsel | External Counsel |
| **Communications** | Stakeholder communications | VP Communications | PR Manager |
| **Compliance Officer** | Regulatory compliance | CCO | Compliance Manager |

### 1.2 Escalation Matrix

```
SEVERITY P1 (Critical) → Immediate escalation to CTO + CISO
SEVERITY P2 (High)     → Escalation within 30 minutes
SEVERITY P3 (Medium)   → Escalation within 2 hours
SEVERITY P4 (Low)      → Escalation within 24 hours
```

### 1.3 Contact Information

**Emergency Hotline:** +1-XXX-XXX-XXXX (24/7)  
**Incident Email:** security-incident@tradehub.com  
**Slack Channel:** #incident-response (Private)  
**War Room:** Conference Room A / Zoom Link

---

## 2. INCIDENT CLASSIFICATION

### 2.1 Severity Levels

| Level | Definition | Response Time | Examples |
|-------|------------|---------------|----------|
| **P1 - Critical** | Immediate threat to data, operations, or compliance | < 15 minutes | Data breach, ransomware, key compromise |
| **P2 - High** | Significant security impact | < 30 minutes | Unauthorized access, DDoS, sanctions violation |
| **P3 - Medium** | Limited security impact | < 2 hours | Failed login attempts, minor vulnerabilities |
| **P4 - Low** | Minimal security impact | < 24 hours | Policy violations, informational alerts |

### 2.2 Incident Types

- **Data Breach:** Unauthorized access to sensitive data
- **Cryptographic Compromise:** Encryption key leakage
- **Access Control Violation:** Unauthorized system access
- **Compliance Breach:** Sanctions, AML, KYC violations
- **Availability Incident:** DDoS, system outage
- **Malware/Ransomware:** Malicious software infection
- **Insider Threat:** Malicious employee activity
- **Third-Party Breach:** Vendor/supplier compromise

---

## 3. RESPONSE PHASES

### Phase 1: DETECTION & IDENTIFICATION

**Objective:** Identify and classify the incident

**Actions:**
1. ✅ **Alert Received** - Via monitoring, user report, or external notification
2. ✅ **Initial Assessment** - Determine if genuine incident
3. ✅ **Severity Classification** - Assign P1-P4 severity
4. ✅ **Incident Declaration** - Formally declare incident
5. ✅ **Team Activation** - Notify incident response team
6. ✅ **War Room Setup** - Establish communication channel

**Timeline:** 0-15 minutes

**Deliverables:**
- Incident ticket created
- Severity assigned
- Team notified
- Initial timeline documented

---

### Phase 2: CONTAINMENT

**Objective:** Limit the scope and impact of the incident

**Short-Term Containment (0-1 hour):**
1. ✅ **Isolate Affected Systems** - Network segmentation
2. ✅ **Revoke Compromised Credentials** - Disable accounts
3. ✅ **Enable Kill Switch** - If available
4. ✅ **Block Malicious IPs** - Firewall rules
5. ✅ **Preserve Evidence** - Take snapshots, logs

**Long-Term Containment (1-24 hours):**
1. ✅ **Implement Temporary Fixes** - Patches, workarounds
2. ✅ **Enhanced Monitoring** - Increase logging
3. ✅ **Backup Verification** - Ensure clean backups
4. ✅ **Communication Plan** - Prepare stakeholder notifications

**Timeline:** 0-24 hours

**Deliverables:**
- Containment status report
- Evidence preserved
- Temporary fixes deployed
- Stakeholder notification drafted

---

### Phase 3: ERADICATION

**Objective:** Remove the threat and vulnerabilities

**Actions:**
1. ✅ **Root Cause Analysis** - Identify attack vector
2. ✅ **Remove Malware** - Clean infected systems
3. ✅ **Close Vulnerabilities** - Patch security gaps
4. ✅ **Credential Rotation** - Reset all affected credentials
5. ✅ **System Hardening** - Implement additional controls
6. ✅ **Verification** - Confirm threat eliminated

**Timeline:** 1-72 hours

**Deliverables:**
- Root cause analysis report
- Vulnerability remediation plan
- System hardening checklist
- Verification test results

---

### Phase 4: RECOVERY

**Objective:** Restore normal operations safely

**Actions:**
1. ✅ **System Restoration** - Rebuild from clean backups
2. ✅ **Gradual Reactivation** - Phased service restoration
3. ✅ **Enhanced Monitoring** - Watch for recurrence
4. ✅ **User Communication** - Notify users of restoration
5. ✅ **Validation Testing** - Confirm functionality
6. ✅ **Performance Monitoring** - Ensure normal operations

**Timeline:** 24-168 hours (1-7 days)

**Deliverables:**
- Recovery plan executed
- Services restored
- Monitoring enhanced
- Users notified

---

### Phase 5: POST-INCIDENT REVIEW

**Objective:** Learn and improve

**Actions:**
1. ✅ **Post-Mortem Meeting** - Within 7 days
2. ✅ **Timeline Documentation** - Complete incident timeline
3. ✅ **Lessons Learned** - Identify improvements
4. ✅ **Process Updates** - Update playbooks
5. ✅ **Training Plan** - Address knowledge gaps
6. ✅ **Compliance Reporting** - Regulatory notifications

**Timeline:** 7-14 days post-incident

**Deliverables:**
- Post-mortem report
- Lessons learned document
- Updated playbooks
- Compliance reports filed

---

## 4. SCENARIO-SPECIFIC PLAYBOOKS

### 4.1 SCENARIO: Encryption Key Leakage

**Severity:** P1 - CRITICAL  
**GDPR Impact:** High - Personal data at risk  
**Response Time:** Immediate (< 15 minutes)

#### DETECTION
- ✅ Key found in logs, code repository, or external system
- ✅ Unauthorized decryption attempts detected
- ✅ Employee reports key exposure

#### IMMEDIATE ACTIONS (0-30 minutes)

**Step 1: Activate Incident Response**
```bash
# Notify team
SEVERITY=P1 INCIDENT_TYPE="KEY_COMPROMISE" ./notify-team.sh

# Create incident ticket
JIRA_PROJECT=SEC PRIORITY=P1 SUMMARY="Encryption key leakage detected"
```

**Step 2: Assess Scope**
- ✅ Identify which key version was compromised (v1, v2, v3)
- ✅ Determine exposure duration
- ✅ Identify affected data (IndividualProfile, Company, Documents)
- ✅ Check if key was used for decryption

**Step 3: Immediate Containment**
```bash
# Rotate to new key version immediately
# Update application.properties
encryption.key.current.version=4
encryption.key.v4=<NEW_KEY_GENERATED>

# Restart application with new key
kubectl rollout restart deployment/tradehub-backend

# Revoke compromised key from secrets manager
aws secretsmanager delete-secret --secret-id encryption-key-v3
```

**Step 4: Trigger Emergency Re-Encryption**
```java
// Execute via admin endpoint
POST /api/admin/security/emergency-key-rotation
Authorization: Bearer <ADMIN_TOKEN>

{
  "reason": "Key compromise - incident #INC-2026-001",
  "compromisedKeyVersion": 3,
  "newKeyVersion": 4
}
```

#### CONTAINMENT (30 minutes - 2 hours)

**Step 5: Audit Data Access**
```sql
-- Check for unauthorized decryption attempts
SELECT * FROM audit_logs 
WHERE action LIKE '%DECRYPT%' 
  AND timestamp >= DATE_SUB(NOW(), INTERVAL 7 DAY)
  AND (user_id NOT IN (SELECT id FROM users WHERE role = 'ADMIN')
       OR ip_address NOT IN ('10.0.0.0/8'))
ORDER BY timestamp DESC;

-- Check for data exports
SELECT * FROM audit_logs 
WHERE action IN ('GDPR_EXPORT', 'DATA_DOWNLOAD')
  AND timestamp >= DATE_SUB(NOW(), INTERVAL 7 DAY)
ORDER BY timestamp DESC;
```

**Step 6: Identify Affected Users**
```sql
-- Find all records encrypted with compromised key
SELECT COUNT(*) FROM individual_profiles 
WHERE government_id_number LIKE 'v3:%';

SELECT COUNT(*) FROM companies 
WHERE tax_id LIKE 'v3:%' OR vat_number LIKE 'v3:%';
```

#### ERADICATION (2-24 hours)

**Step 7: Complete Re-Encryption**
```bash
# Monitor key rotation job
tail -f /var/log/tradehub/key-rotation.log

# Verify all data re-encrypted
SELECT 
  'individual_profiles' as table_name,
  COUNT(*) as total,
  SUM(CASE WHEN government_id_number LIKE 'v4:%' THEN 1 ELSE 0 END) as re_encrypted
FROM individual_profiles
UNION ALL
SELECT 
  'companies',
  COUNT(*),
  SUM(CASE WHEN tax_id LIKE 'v4:%' THEN 1 ELSE 0 END)
FROM companies;
```

**Step 8: Forensic Analysis**
- ✅ Review git history for key exposure
- ✅ Check CloudWatch/application logs
- ✅ Analyze access patterns
- ✅ Identify root cause (misconfiguration, insider, external)

#### RECOVERY (24-72 hours)

**Step 9: Verify Security**
```bash
# Scan codebase for hardcoded keys
git secrets --scan-history

# Verify environment variables
kubectl get secret tradehub-secrets -o yaml | grep -i "key"

# Test encryption/decryption
curl -X POST https://api.tradehub.com/api/test/encryption \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{"plaintext": "test data"}'
```

**Step 10: User Notification (if GDPR breach)**
```
IF data_accessed = TRUE THEN
  - Notify affected users within 72 hours
  - File GDPR breach notification with DPA
  - Prepare public statement
END IF
```

#### POST-INCIDENT (7-14 days)

**Step 11: Lessons Learned**
- ✅ How was key exposed?
- ✅ Why wasn't it detected earlier?
- ✅ What controls failed?
- ✅ How to prevent recurrence?

**Step 12: Improvements**
- ✅ Implement secrets scanning in CI/CD
- ✅ Enable AWS Secrets Manager rotation
- ✅ Add key access monitoring
- ✅ Conduct security training

---

### 4.2 SCENARIO: Sanctions Status Change After Onboarding

**Severity:** P2 - HIGH  
**Compliance Impact:** FATF, OFAC violation risk  
**Response Time:** < 30 minutes

#### DETECTION
- ✅ Sanctions screening service returns new match
- ✅ Manual review identifies sanctioned entity
- ✅ Regulatory authority notification

#### IMMEDIATE ACTIONS (0-30 minutes)

**Step 1: Freeze Account**
```java
// Immediately suspend company account
POST /api/admin/compliance/freeze-account
{
  "companyId": 12345,
  "reason": "SANCTIONS_MATCH",
  "incidentId": "INC-2026-002"
}
```

**Step 2: Block Transactions**
```sql
-- Cancel all pending transactions
UPDATE escrow_payments 
SET status = 'FROZEN', 
    frozen_reason = 'SANCTIONS_COMPLIANCE',
    frozen_at = NOW()
WHERE company_id = 12345 
  AND status IN ('PENDING', 'HELD');

-- Block new RFQs/Bids
UPDATE companies 
SET sanctions_status = 'FLAGGED',
    is_active = FALSE
WHERE id = 12345;
```

**Step 3: Notify Compliance Team**
```bash
# Send immediate alert
SEVERITY=P2 \
INCIDENT_TYPE="SANCTIONS_VIOLATION" \
COMPANY_ID=12345 \
./notify-compliance-team.sh
```

#### CONTAINMENT (30 minutes - 4 hours)

**Step 4: Investigate Transactions**
```sql
-- Review all historical transactions
SELECT 
  e.id,
  e.amount,
  e.currency,
  e.status,
  e.created_at,
  r.title as rfq_title,
  b.amount as bid_amount
FROM escrow_payments e
JOIN bids b ON e.bid_id = b.id
JOIN rfqs r ON b.rfq_id = r.id
WHERE e.buyer_company_id = 12345 
   OR e.seller_company_id = 12345
ORDER BY e.created_at DESC;
```

**Step 5: Assess Counterparties**
```sql
-- Identify all trading partners
SELECT DISTINCT
  CASE 
    WHEN e.buyer_company_id = 12345 THEN e.seller_company_id
    ELSE e.buyer_company_id
  END as counterparty_id,
  c.legal_name,
  COUNT(*) as transaction_count,
  SUM(e.amount) as total_value
FROM escrow_payments e
JOIN companies c ON c.id = CASE 
  WHEN e.buyer_company_id = 12345 THEN e.seller_company_id
  ELSE e.buyer_company_id
END
WHERE e.buyer_company_id = 12345 OR e.seller_company_id = 12345
GROUP BY counterparty_id, c.legal_name;
```

#### ERADICATION (4-24 hours)

**Step 6: Legal Review**
- ✅ Consult legal counsel
- ✅ Determine regulatory reporting requirements
- ✅ Assess fund seizure obligations
- ✅ Review terms of service violations

**Step 7: Regulatory Reporting**
```
IF jurisdiction = 'US' THEN
  - File SAR (Suspicious Activity Report) with FinCEN
  - Report to OFAC if SDN list match
ELSE IF jurisdiction = 'EU' THEN
  - Report to national FIU
  - Notify EU sanctions authority
END IF

Timeline: Within 24-48 hours
```

#### RECOVERY (24-72 hours)

**Step 8: Account Termination**
```java
// Terminate account permanently
POST /api/admin/compliance/terminate-account
{
  "companyId": 12345,
  "reason": "SANCTIONS_VIOLATION",
  "legalBasis": "OFAC SDN List Match",
  "retainData": true,
  "retentionPeriod": "7_YEARS"
}
```

**Step 9: Fund Handling**
```
IF funds_held = TRUE THEN
  - Freeze funds indefinitely
  - Await regulatory guidance
  - Do NOT release to sanctioned entity
ELSE
  - Document that no funds held
END IF
```

#### POST-INCIDENT (7-14 days)

**Step 10: Process Improvement**
- ✅ Why wasn't entity detected during onboarding?
- ✅ Update sanctions screening frequency
- ✅ Enhance UBO verification
- ✅ Implement real-time screening

---

### 4.3 SCENARIO: Admin Credential Compromise

**Severity:** P1 - CRITICAL  
**Impact:** Full system access, data breach risk  
**Response Time:** Immediate (< 15 minutes)

#### DETECTION
- ✅ Unusual admin activity detected
- ✅ Login from suspicious location/IP
- ✅ Admin reports credential theft
- ✅ MFA bypass attempt

#### IMMEDIATE ACTIONS (0-15 minutes)

**Step 1: Revoke Access**
```java
// Immediately disable admin account
POST /api/admin/security/revoke-admin-access
{
  "adminUserId": 789,
  "reason": "CREDENTIAL_COMPROMISE",
  "revokeAllSessions": true
}
```

**Step 2: Blacklist Tokens**
```java
// Blacklist all JWT tokens for user
POST /api/admin/security/blacklist-all-tokens
{
  "userId": 789,
  "reason": "CREDENTIAL_COMPROMISE"
}
```

**Step 3: Block IP Addresses**
```bash
# Add suspicious IPs to firewall
iptables -A INPUT -s 203.0.113.45 -j DROP
iptables -A INPUT -s 198.51.100.23 -j DROP

# Update WAF rules
aws wafv2 update-ip-set --name BlockedIPs \
  --addresses 203.0.113.45/32 198.51.100.23/32
```

#### CONTAINMENT (15 minutes - 2 hours)

**Step 4: Audit Admin Actions**
```sql
-- Review all admin actions in last 7 days
SELECT 
  al.*,
  u.email as admin_email
FROM audit_logs al
JOIN users u ON al.user_id = u.id
WHERE al.user_id = 789
  AND al.timestamp >= DATE_SUB(NOW(), INTERVAL 7 DAY)
ORDER BY al.timestamp DESC;

-- Check for privilege escalation
SELECT * FROM audit_logs
WHERE action IN ('ROLE_CHANGE', 'PERMISSION_GRANT', 'ADMIN_CREATE')
  AND user_id = 789;

-- Check for data exports
SELECT * FROM audit_logs
WHERE action LIKE '%EXPORT%' OR action LIKE '%DOWNLOAD%'
  AND user_id = 789;
```

**Step 5: Identify Unauthorized Changes**
```sql
-- Check for unauthorized user modifications
SELECT * FROM audit_logs
WHERE action IN ('USER_UPDATE', 'USER_DELETE', 'USER_CREATE')
  AND user_id = 789
  AND timestamp >= DATE_SUB(NOW(), INTERVAL 7 DAY);

-- Check for sanctions status changes
SELECT * FROM audit_logs
WHERE action = 'SANCTIONS_UPDATE'
  AND user_id = 789;

-- Check for escrow releases
SELECT * FROM audit_logs
WHERE action LIKE '%ESCROW_RELEASE%'
  AND user_id = 789;
```

#### ERADICATION (2-24 hours)

**Step 6: Rollback Unauthorized Changes**
```sql
-- Revert unauthorized sanctions changes
UPDATE companies 
SET sanctions_status = 'PENDING_REVIEW'
WHERE id IN (
  SELECT entity_id FROM audit_logs
  WHERE action = 'SANCTIONS_UPDATE'
    AND user_id = 789
    AND timestamp >= DATE_SUB(NOW(), INTERVAL 7 DAY)
);
```

**Step 7: Reset All Admin Credentials**
```bash
# Force password reset for all admins
UPDATE users 
SET password_reset_required = TRUE,
    password_reset_token = UUID(),
    password_reset_expires = DATE_ADD(NOW(), INTERVAL 24 HOUR)
WHERE role = 'ADMIN';
```

**Step 8: Enable Enhanced MFA**
```java
// Require hardware MFA for all admins
POST /api/admin/security/enforce-hardware-mfa
{
  "scope": "ALL_ADMINS",
  "allowedMethods": ["YUBIKEY", "FIDO2"],
  "gracePeriod": "24_HOURS"
}
```

#### RECOVERY (24-72 hours)

**Step 9: Restore Legitimate Access**
```bash
# Create new admin account for affected user
# with temporary credentials
./create-admin-account.sh \
  --email admin@tradehub.com \
  --temp-password <SECURE_PASSWORD> \
  --require-mfa true
```

**Step 10: Verify System Integrity**
```bash
# Run security audit
./security-audit.sh --full-scan

# Verify audit log integrity
curl -X POST https://api.tradehub.com/api/admin/audit/verify-chain \
  -H "Authorization: Bearer $NEW_ADMIN_TOKEN"
```

#### POST-INCIDENT (7-14 days)

**Step 11: Security Enhancements**
- ✅ Implement IP whitelisting for admin access
- ✅ Require hardware MFA for all admins
- ✅ Enable admin session recording
- ✅ Implement 4-eyes principle for critical actions
- ✅ Add anomaly detection for admin behavior

---

## 5. COMMUNICATION PROTOCOLS

### 5.1 Internal Communication

**During Incident:**
- ✅ Use dedicated Slack channel: #incident-response
- ✅ Hourly status updates to leadership
- ✅ Document all decisions in incident ticket

**Stakeholders:**
- ✅ Executive Team: Immediate notification for P1/P2
- ✅ Engineering Team: As needed for remediation
- ✅ Legal/Compliance: For all P1/P2 incidents
- ✅ Customer Support: For user-facing impacts

### 5.2 External Communication

**Regulatory Notifications:**
- ✅ GDPR Breach: Within 72 hours to DPA
- ✅ OFAC Violation: Within 10 days to OFAC
- ✅ SAR Filing: Within 30 days to FinCEN

**Customer Notifications:**
- ✅ Data Breach: Within 72 hours (GDPR)
- ✅ Service Outage: Real-time status page
- ✅ Security Advisory: As needed

**Template:**
```
Subject: Security Incident Notification - [INCIDENT_ID]

Dear [Customer/Regulator],

We are writing to inform you of a security incident that occurred on [DATE].

What Happened:
[Brief description]

What Information Was Involved:
[Data types affected]

What We Are Doing:
[Response actions]

What You Should Do:
[Recommended actions]

Contact Information:
security@tradehub.com

Sincerely,
TradeHub Security Team
```

---

## 6. POST-INCIDENT REVIEW

### 6.1 Post-Mortem Template

**Incident Summary:**
- Incident ID:
- Date/Time:
- Severity:
- Duration:
- Impact:

**Timeline:**
- Detection:
- Containment:
- Eradication:
- Recovery:
- Closure:

**Root Cause:**
- Primary cause:
- Contributing factors:

**What Went Well:**
- 

**What Went Wrong:**
- 

**Action Items:**
| Action | Owner | Due Date | Status |
|--------|-------|----------|--------|
|        |       |          |        |

### 6.2 Metrics to Track

- Time to detect (TTD)
- Time to contain (TTC)
- Time to eradicate (TTE)
- Time to recover (TTR)
- Total incident duration
- Data records affected
- Financial impact
- Regulatory fines

---

## APPENDIX A: CONTACT LIST

[Redacted - Internal Use Only]

## APPENDIX B: COMPLIANCE REQUIREMENTS

**GDPR Article 33 - Breach Notification:**
- Notification to DPA within 72 hours
- Include nature of breach, affected data, likely consequences, measures taken

**NIST SP 800-61:**
- Preparation, Detection, Containment, Eradication, Recovery, Post-Incident

**ISO 27001 Clause 5.24:**
- Information security incident management planning and preparation

---

**END OF PLAYBOOK**

*This document must be reviewed and updated quarterly.*  
*Next Review Date: April 15, 2026*
