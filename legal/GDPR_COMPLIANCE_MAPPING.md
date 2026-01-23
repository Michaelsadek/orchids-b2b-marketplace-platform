# GDPR Compliance Mapping

**Teleport B2B Import-Export Marketplace**

**Version:** 1.0  
**Last Updated:** January 20, 2026

---

## Overview

This document maps GDPR requirements to the specific technical and organizational controls implemented in the Teleport platform. It serves as auditable evidence of compliance for regulators, enterprise customers, and ISO 27001/SOC 2 certification.

---

## Article-by-Article Compliance

### Chapter II: Principles

| Article | Requirement | Implementation | Evidence |
|---------|-------------|----------------|----------|
| **Art. 5(1)(a)** | Lawfulness, fairness, transparency | Legal basis documented for each processing activity; Privacy Policy published | `legal/PRIVACY_POLICY.md` Section 3 |
| **Art. 5(1)(b)** | Purpose limitation | Data used only for stated purposes; no secondary processing without consent | Privacy Policy Section 2; Service Terms |
| **Art. 5(1)(c)** | Data minimization | Only necessary fields collected; no optional tracking by default | DTO validation; Database schema |
| **Art. 5(1)(d)** | Accuracy | Users can update data via Account Settings; automated validation | `SecureAuthController` profile endpoints |
| **Art. 5(1)(e)** | Storage limitation | Retention policy defined; automated deletion after periods | `DATA_RETENTION_POLICY.md`; Scheduled jobs |
| **Art. 5(1)(f)** | Integrity & confidentiality | Encryption, access controls, audit logging | `SECURITY_MODEL.md` Section 6 |
| **Art. 5(2)** | Accountability | Documented policies, DPIA records, audit trails | This document; Audit logs |

### Chapter III: Rights of the Data Subject

| Article | Right | Implementation | User Action | Response Time |
|---------|-------|----------------|-------------|---------------|
| **Art. 13-14** | Transparency | Privacy Policy, Cookie Policy | N/A | Published |
| **Art. 15** | Right of Access | `GdprComplianceService.exportUserData()` | Account Settings → Data Export | 30 days |
| **Art. 16** | Right to Rectification | Profile edit functionality | Account Settings → Edit Profile | Immediate |
| **Art. 17** | Right to Erasure | `GdprComplianceService.deleteUserData()` | Account Settings → Delete Account | 30 days |
| **Art. 18** | Right to Restriction | Account deactivation | Contact DPO | 30 days |
| **Art. 20** | Right to Portability | JSON export via API | Account Settings → Data Export | 30 days |
| **Art. 21** | Right to Object | Unsubscribe links; objection process | Settings or email DPO | 30 days |
| **Art. 22** | Automated Decision-Making | No solely automated decisions with legal effect | N/A | N/A |

### Implementation Details

**Article 15 - Right of Access:**
```java
// GdprComplianceService.java
public UserDataExport exportUserData(Long userId) {
    User user = userRepository.findById(userId).orElseThrow();
    
    UserDataExport export = new UserDataExport();
    export.setPersonalData(sanitizeUserData(user));
    export.setTransactions(rfqRepository.findByCreatorId(userId));
    export.setBids(bidRepository.findByBidderId(userId));
    export.setDocuments(documentRepository.findByOwnerId(userId));
    export.setAuditLogs(auditLogRepository.findByUserId(userId));
    export.setGeneratedAt(LocalDateTime.now());
    
    auditLogService.log(user, "DATA_EXPORT_REQUESTED", "User", userId, 
        "GDPR data export generated", null, null);
    
    return export;
}
```

**Article 17 - Right to Erasure:**
```java
// GdprComplianceService.java
@Transactional
public void deleteUserData(Long userId, String reason) {
    User user = userRepository.findById(userId).orElseThrow();
    
    // 1. Anonymize user data (can't delete due to financial records)
    user.setEmail("[DELETED-" + userId + "]@anonymized.teleport.io");
    user.setName("[Deleted User]");
    user.setPhone(null);
    user.setAvatar(null);
    user.setIsActive(false);
    user.setDeletedAt(LocalDateTime.now());
    
    // 2. Retain transaction records (legal requirement)
    // - RFQs, payments kept but user reference anonymized
    
    // 3. Delete non-essential data
    documentsService.deleteUserDocuments(userId);
    messageService.deleteUserMessages(userId);
    
    // 4. Log for compliance
    auditLogService.log(user, "ACCOUNT_DELETION_REQUESTED", "User", userId,
        "GDPR erasure request: " + reason, null, null);
    
    userRepository.save(user);
}
```

### Chapter IV: Controller and Processor

| Article | Requirement | Implementation | Evidence |
|---------|-------------|----------------|----------|
| **Art. 24** | Controller responsibility | DPO appointed; policies documented | Organizational structure |
| **Art. 25** | Data protection by design | Security-first architecture; privacy defaults | `SECURITY_MODEL.md` |
| **Art. 28** | Processor agreements | DPA template for all sub-processors | `legal/DATA_PROCESSING_AGREEMENT.md` |
| **Art. 30** | Records of processing | Processing activities register maintained | Internal register (on request) |
| **Art. 32** | Security of processing | See comprehensive security controls below | `SECURITY_MODEL.md` |
| **Art. 33** | Breach notification (DPA) | 72-hour notification process | `INCIDENT_RESPONSE_PLAYBOOK.md` |
| **Art. 34** | Breach notification (subjects) | High-risk notification process | `ops/ONCALL_RUNBOOK.md` |
| **Art. 35** | DPIA | Conducted for high-risk processing | DPIA records (internal) |
| **Art. 37-39** | DPO | DPO designated and contactable | dpo@teleport.io |

---

## Technical Controls Mapping (Art. 32)

### Encryption Controls

| Control | Implementation | Standard | Evidence |
|---------|----------------|----------|----------|
| **Encryption in Transit** | TLS 1.3 enforced | AES-256-GCM | Security config; Load balancer |
| **Encryption at Rest** | Database encryption | AES-256 | RDS/GCP config |
| **Field-Level Encryption** | Sensitive PII encrypted | AES-256-GCM | `EncryptionService.java` |
| **Password Hashing** | BCrypt (cost 12) | OWASP recommended | `SecurityConfig.java` |
| **Key Management** | AWS KMS / GCP KMS | FIPS 140-2 | Cloud config |

### Access Controls

| Control | Implementation | Evidence |
|---------|----------------|----------|
| **Authentication** | JWT + Refresh tokens | `JwtTokenProvider.java` |
| **Authorization (RBAC)** | Role-based access | `Role.java`; `@PreAuthorize` annotations |
| **Authorization (Ownership)** | Resource-level checks | `OwnershipValidationService.java` |
| **Token Revocation** | Blacklist on logout | `JwtTokenProvider.revokeToken()` |
| **Account Lockout** | 5 failures → 15 min lock | `SecureAuthController.java` |
| **Session Timeout** | 15 min access, 7 day refresh | Token configuration |

### Input Validation

| Control | Implementation | Evidence |
|---------|----------------|----------|
| **DTO Validation** | Jakarta Bean Validation | All DTO classes |
| **SQL Injection Prevention** | Prepared statements | JPA/Hibernate |
| **XSS Prevention** | Input sanitization filter | `InputSanitizationFilter.java` |
| **Path Traversal Prevention** | Pattern matching on paths | `InputSanitizationFilter.java` |
| **File Upload Validation** | Type whitelist + magic bytes | `SecureDocumentService.java` |

### Audit & Monitoring

| Control | Implementation | Evidence |
|---------|----------------|----------|
| **Audit Logging** | All sensitive actions logged | `AuditLogService.java` |
| **Log Integrity** | Append-only database table | `audit_logs` schema |
| **Security Event Logging** | Failed auth, access denials | `AuditLog.AuditAction` enum |
| **Log Retention** | 7 years for audit logs | `DATA_RETENTION_POLICY.md` |
| **Monitoring** | Datadog integration | `ops/MONITORING_ARCHITECTURE.md` |

---

## Data Flow Mapping

### Personal Data Flows

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         DATA FLOW DIAGRAM                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐                     │
│  │    USER     │    │   TELEPORT  │    │ SUB-PROC.  │                     │
│  │   (Input)   │───▶│  (Process)  │───▶│  (Store)   │                     │
│  └─────────────┘    └─────────────┘    └─────────────┘                     │
│        │                  │                  │                              │
│        │                  │                  │                              │
│        ▼                  ▼                  ▼                              │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                       DATA CATEGORIES                               │   │
│  │                                                                     │   │
│  │  Registration    Processing       Storage         Purpose           │   │
│  │  ────────────    ──────────       ───────         ───────           │   │
│  │  Email ─────────▶ Hash lookup ───▶ MySQL ────────▶ Authentication   │   │
│  │  Password ──────▶ BCrypt hash ───▶ MySQL ────────▶ Authentication   │   │
│  │  Name ──────────▶ Stored ────────▶ MySQL ────────▶ Display/Comms    │   │
│  │  Company ───────▶ KYB verify ────▶ MySQL + S3 ───▶ Compliance       │   │
│  │  Passport ──────▶ KYC verify ────▶ Encrypted ────▶ AML compliance   │   │
│  │  Transactions ──▶ Logging ───────▶ MySQL ────────▶ Service/Audit    │   │
│  │  IP Address ────▶ Rate limit ────▶ Redis ────────▶ Security         │   │
│  │                                                                     │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                    SUB-PROCESSORS                                   │   │
│  │                                                                     │   │
│  │  Stripe ────────▶ Payment data (no card numbers)                    │   │
│  │  AWS/GCP ───────▶ All data (encrypted at rest)                      │   │
│  │  KYC Provider ──▶ Identity documents                                │   │
│  │                                                                     │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Cross-Border Transfers

| Destination | Data Categories | Legal Basis | Safeguard |
|-------------|-----------------|-------------|-----------|
| **AWS EU (Ireland)** | All data | Adequacy | EU region primary |
| **AWS US** | Backups only | SCCs | Standard Contractual Clauses |
| **Stripe US** | Payment refs | SCCs | Stripe DPA + SCCs |
| **[KYC Provider]** | Identity docs | [Specify] | [DPA in place] |

---

## Breach Response Timeline

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    BREACH RESPONSE TIMELINE                                 │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  HOUR 0          HOUR 24         HOUR 48         HOUR 72                   │
│     │               │               │               │                       │
│     ▼               ▼               ▼               ▼                       │
│  ┌──────┐       ┌──────┐       ┌──────┐       ┌──────┐                     │
│  │DETECT│──────▶│ASSESS│──────▶│NOTIFY│──────▶│REPORT│                     │
│  │      │       │      │       │  DPA │       │PUBLIC│                     │
│  └──────┘       └──────┘       └──────┘       └──────┘                     │
│                                                                             │
│  Actions:       Actions:       Actions:       Actions:                      │
│  - Alert        - Scope        - DPA form     - Press (if req)             │
│  - Contain      - Impact       - DPO sign     - Customer FAQ               │
│  - Preserve     - Root cause   - Submit       - Enhanced support           │
│  - Page team    - Document     - Log          - Regulatory update          │
│                                                                             │
│  Owner:         Owner:         Owner:         Owner:                        │
│  On-Call        Security Lead  DPO            CEO/Comms                     │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Compliance Checklist

### Documentation

- [x] Privacy Policy (GDPR Art. 13-14)
- [x] Terms of Service
- [x] Cookie Policy
- [x] Data Processing Agreement template
- [ ] Processing Activities Register (Art. 30) - Internal document
- [ ] DPIA records - Per high-risk processing

### Technical Controls

- [x] Right of Access implementation
- [x] Right to Erasure implementation
- [x] Right to Data Portability (JSON export)
- [x] Consent management (marketing preferences)
- [x] Encryption in transit (TLS 1.3)
- [x] Encryption at rest (AES-256)
- [x] Access controls (RBAC + Ownership)
- [x] Audit logging
- [x] Breach detection capability
- [x] Retention and deletion automation

### Organizational Measures

- [ ] DPO formally appointed
- [ ] Staff training records
- [ ] Sub-processor register
- [ ] Breach notification procedure tested
- [ ] Regular compliance reviews scheduled

---

## Audit Evidence Repository

| Document | Location | Last Review |
|----------|----------|-------------|
| Privacy Policy | `/legal/PRIVACY_POLICY.md` | Jan 2026 |
| Terms of Service | `/legal/TERMS_OF_SERVICE.md` | Jan 2026 |
| DPA Template | `/legal/DATA_PROCESSING_AGREEMENT.md` | Jan 2026 |
| Cookie Policy | `/legal/COOKIE_POLICY.md` | Jan 2026 |
| Security Model | `/SECURITY_MODEL.md` | Jan 2026 |
| Data Retention | `/DATA_RETENTION_POLICY.md` | Jan 2026 |
| Incident Response | `/INCIDENT_RESPONSE_PLAYBOOK.md` | Jan 2026 |
| Processing Register | Internal | TBD |
| DPIA Records | Internal | TBD |

---

*This document is subject to annual review and update upon material changes to processing activities.*

*Document Version: 1.0 | Last Updated: January 2026*
