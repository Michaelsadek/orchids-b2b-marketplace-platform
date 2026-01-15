# 📋 DATA RETENTION & SECURE DELETION POLICY
## B2B Import-Export Marketplace Platform

**Policy Number:** DRP-2026-001  
**Version:** 1.0  
**Effective Date:** January 15, 2026  
**Owner:** Data Protection Officer (DPO)  
**Review Cycle:** Annual

**Compliance Framework:**
- GDPR Articles 5(1)(e), 17, 25
- ISO/IEC 27001:2022 - Clause 8.11
- NIST SP 800-88 Rev. 1 (Media Sanitization)
- SOX Section 802 (7-year retention)
- FATF Recommendation 11 (5-year minimum)

---

## 1. RETENTION PERIODS

### 1.1 Personal Identification Data

| Data Type | Retention Period | Legal Basis | Deletion Method |
|-----------|------------------|-------------|-----------------|
| **Passport Number** | Active + 90 days | GDPR Art. 6(1)(b) | Cryptographic erasure |
| **National ID Number** | Active + 90 days | GDPR Art. 6(1)(b) | Cryptographic erasure |
| **Driver's License** | Active + 90 days | GDPR Art. 6(1)(b) | Cryptographic erasure |
| **Social Security Number** | Active + 90 days | GDPR Art. 6(1)(b) | Cryptographic erasure |
| **Biometric Data (Selfie)** | Active + 30 days | GDPR Art. 9(2)(a) | Secure deletion + overwrite |

**Active Period:** While user account is active  
**Post-Termination:** 90 days grace period for dispute resolution  
**Exception:** Legal hold overrides retention period

### 1.2 Tax & Financial Identifiers

| Data Type | Retention Period | Legal Basis | Deletion Method |
|-----------|------------------|-------------|-----------------|
| **Tax ID (TIN)** | Active + 7 years | SOX, IRS regulations | Cryptographic erasure |
| **VAT Number** | Active + 7 years | EU VAT Directive | Cryptographic erasure |
| **Bank Account Number** | Active + 7 years | AML regulations | Cryptographic erasure |
| **SWIFT/IBAN** | Active + 7 years | AML regulations | Cryptographic erasure |

**Rationale:** Tax authorities require 7-year audit trail

### 1.3 Verification Documents

| Document Type | Retention Period | Legal Basis | Storage Location |
|---------------|------------------|-------------|------------------|
| **Passport Scan** | Active + 7 years | AML/KYC | S3 encrypted |
| **Utility Bill** | Active + 7 years | AML/KYC | S3 encrypted |
| **Bank Statement** | Active + 7 years | AML/KYC | S3 encrypted |
| **Articles of Incorporation** | Active + 10 years | Corporate law | S3 encrypted |
| **UBO Declaration** | Active + 7 years | FATF Rec. 24 | S3 encrypted |

**Deletion Method:** S3 object deletion + lifecycle policy

### 1.4 Transaction & Audit Data

| Data Type | Retention Period | Legal Basis | Deletion Method |
|-----------|------------------|-------------|-----------------|
| **Audit Logs** | 7 years | SOX, ISO 27001 | Archive to cold storage |
| **Transaction Records** | 7 years | AML, FATF | Archive to cold storage |
| **Escrow Records** | 7 years | Financial regulations | Archive to cold storage |
| **Sanctions Screening** | 7 years | OFAC, EU sanctions | Archive to cold storage |
| **Fraud Detection Logs** | 7 years | AML regulations | Archive to cold storage |

**Archive Strategy:** Move to AWS Glacier after 1 year

### 1.5 Communication Data

| Data Type | Retention Period | Legal Basis | Deletion Method |
|-----------|------------------|-------------|-----------------|
| **Chat Messages** | Active + 1 year | Business necessity | Soft delete |
| **Email Communications** | Active + 3 years | Business necessity | Soft delete |
| **Notification History** | Active + 90 days | Business necessity | Hard delete |
| **Support Tickets** | Closed + 3 years | Business necessity | Archive |

---

## 2. RETENTION SCHEDULE MATRIX

```
┌─────────────────────────────────────────────────────────────────┐
│                    DATA RETENTION TIMELINE                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Biometric Data:     [Active]──[30 days]──[DELETE]              │
│                                                                  │
│  Passport/ID:        [Active]──[90 days]──[DELETE]              │
│                                                                  │
│  Tax IDs:            [Active]──[7 years]──[DELETE]              │
│                                                                  │
│  Documents:          [Active]──[7 years]──[DELETE]              │
│                                                                  │
│  Audit Logs:         [Active]──[1 year]──[Archive]──[6 years]   │
│                                                                  │
│  Transactions:       [Active]──[1 year]──[Archive]──[6 years]   │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 3. DELETION METHODS

### 3.1 Cryptographic Erasure

**Use Case:** Encrypted personal data (passport, tax ID, bank account)

**Method:**
1. Delete encryption key from key management system
2. Mark data as "cryptographically erased" in database
3. Retain encrypted ciphertext (unrecoverable without key)

**Compliance:** GDPR Recital 26, NIST SP 800-88

**Advantages:**
- ✅ Instant deletion
- ✅ Preserves audit trail (encrypted data remains)
- ✅ Meets GDPR "right to erasure"
- ✅ No data recovery possible

**Implementation:**
```java
// Mark key as deleted
keyManagementService.deleteKey(keyVersion);

// Update database record
UPDATE individual_profiles 
SET government_id_number_deleted = TRUE,
    government_id_number_deleted_at = NOW()
WHERE id = ?;

// Encrypted data remains but is unrecoverable
```

### 3.2 Secure Deletion (Overwrite)

**Use Case:** Unencrypted files, temporary data

**Method:**
1. Overwrite data with random bytes (3 passes)
2. Delete file/record
3. Verify deletion

**Compliance:** NIST SP 800-88 (Clear method)

**Implementation:**
```java
// Overwrite file with random data
byte[] randomData = new byte[(int) file.length()];
secureRandom.nextBytes(randomData);
Files.write(file.toPath(), randomData);

// Delete file
Files.delete(file.toPath());
```

### 3.3 Anonymization

**Use Case:** Retain data for analytics while removing PII

**Method:**
1. Replace identifiers with pseudonyms
2. Remove direct identifiers
3. Generalize quasi-identifiers

**Compliance:** GDPR Article 4(5)

**Example:**
```sql
-- Anonymize user data
UPDATE users 
SET email = CONCAT('deleted_', id, '@anonymized.local'),
    first_name = 'DELETED',
    last_name = 'USER',
    phone = NULL,
    date_of_birth = NULL
WHERE id = ?;
```

### 3.4 Archival

**Use Case:** Long-term retention for compliance

**Method:**
1. Move to cold storage (AWS Glacier)
2. Encrypt with long-term keys
3. Maintain retrieval capability

**Implementation:**
```bash
# Move to Glacier after 1 year
aws s3 cp s3://tradehub-documents/2025/ \
  s3://tradehub-archive/2025/ \
  --storage-class GLACIER

# Set lifecycle policy
aws s3api put-bucket-lifecycle-configuration \
  --bucket tradehub-documents \
  --lifecycle-configuration file://lifecycle.json
```

---

## 4. LEGAL HOLD MECHANISM

### 4.1 Legal Hold Override

**Trigger Events:**
- Litigation
- Regulatory investigation
- Dispute escalation
- Subpoena received

**Process:**
1. Legal counsel issues legal hold notice
2. DPO marks affected records with `legal_hold = TRUE`
3. Automated deletion suspended
4. Manual review required for deletion

**Implementation:**
```sql
-- Apply legal hold
UPDATE individual_profiles 
SET legal_hold = TRUE,
    legal_hold_reason = 'Litigation - Case #2026-123',
    legal_hold_applied_by = 'legal@tradehub.com',
    legal_hold_applied_at = NOW()
WHERE id IN (SELECT user_id FROM litigation_cases WHERE case_id = '2026-123');

-- Prevent deletion
CREATE TRIGGER prevent_deletion_on_legal_hold
BEFORE DELETE ON individual_profiles
FOR EACH ROW
BEGIN
  IF OLD.legal_hold = TRUE THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'Cannot delete record under legal hold';
  END IF;
END;
```

### 4.2 Legal Hold Release

**Process:**
1. Legal counsel confirms hold can be lifted
2. DPO removes legal hold flag
3. Normal retention schedule resumes

```sql
-- Release legal hold
UPDATE individual_profiles 
SET legal_hold = FALSE,
    legal_hold_released_by = 'legal@tradehub.com',
    legal_hold_released_at = NOW()
WHERE legal_hold_reason = 'Litigation - Case #2026-123';
```

---

## 5. AUTOMATED PURGE JOBS

### 5.1 Daily Purge Job

**Schedule:** Daily at 2 AM UTC

**Actions:**
- Delete expired notification history (> 90 days)
- Delete expired session tokens
- Delete temporary files (> 24 hours)

### 5.2 Weekly Purge Job

**Schedule:** Sunday at 3 AM UTC

**Actions:**
- Anonymize closed user accounts (> 90 days)
- Delete expired password reset tokens
- Clean up orphaned records

### 5.3 Monthly Purge Job

**Schedule:** 1st of month at 4 AM UTC

**Actions:**
- Cryptographically erase expired personal data
- Archive old audit logs to Glacier
- Delete expired verification documents

### 5.4 Annual Purge Job

**Schedule:** January 1st at 5 AM UTC

**Actions:**
- Delete 7-year-old transaction records
- Delete 7-year-old audit logs from archive
- Generate compliance report

---

## 6. GDPR DATA SUBJECT RIGHTS

### 6.1 Right to Erasure (Article 17)

**Request Process:**
1. User submits deletion request
2. Verify user identity
3. Check for legal hold
4. Execute deletion within 30 days

**Implementation:**
```java
@PostMapping("/api/gdpr/delete-my-data")
public ResponseEntity<?> deleteUserData(@AuthenticatedUser User user) {
    // Check legal hold
    if (user.isLegalHold()) {
        return ResponseEntity.status(403)
            .body("Data deletion blocked due to legal hold");
    }
    
    // Schedule deletion
    gdprComplianceService.scheduleUserDeletion(user.getId());
    
    return ResponseEntity.ok("Deletion scheduled within 30 days");
}
```

### 6.2 Right to Data Portability (Article 20)

**Export Format:** JSON

**Included Data:**
- Profile information
- Transaction history
- Communication history
- Verification status

---

## 7. COMPLIANCE VERIFICATION

### 7.1 Quarterly Audit

**Checklist:**
- [ ] Review retention periods
- [ ] Verify automated purge jobs running
- [ ] Check legal hold compliance
- [ ] Audit deletion logs
- [ ] Verify encryption key rotation

### 7.2 Annual Certification

**Requirements:**
- DPO sign-off on retention compliance
- External audit of deletion procedures
- Update policy based on regulatory changes

---

## 8. EXCEPTIONS & SPECIAL CASES

### 8.1 Deceased Users

**Retention:** Immediate deletion upon notification  
**Exception:** Legal hold or estate settlement

### 8.2 Minors (Under 18)

**Retention:** Shorter periods (Active + 30 days)  
**Compliance:** COPPA, GDPR Article 8

### 8.3 Sanctioned Entities

**Retention:** Indefinite (regulatory requirement)  
**Deletion:** Only upon regulatory approval

---

## APPENDIX A: DELETION VERIFICATION

**Verification Steps:**
1. Query database for deleted records
2. Verify encryption keys deleted
3. Check S3 for deleted documents
4. Confirm audit log entries

**SQL Verification:**
```sql
-- Verify cryptographic erasure
SELECT COUNT(*) FROM individual_profiles 
WHERE government_id_number_deleted = TRUE
  AND government_id_number_deleted_at >= DATE_SUB(NOW(), INTERVAL 30 DAY);

-- Verify document deletion
SELECT COUNT(*) FROM documents 
WHERE deleted_at IS NOT NULL
  AND deleted_at >= DATE_SUB(NOW(), INTERVAL 30 DAY);
```

---

## APPENDIX B: REGULATORY REFERENCES

- **GDPR:** Articles 5(1)(e), 17, 25
- **NIST SP 800-88:** Media Sanitization Guidelines
- **ISO 27001:** Clause 8.11 (Secure Disposal)
- **SOX:** Section 802 (7-year retention)
- **FATF:** Recommendation 11 (Record Keeping)

---

**Policy Approval:**

| Role | Name | Signature | Date |
|------|------|-----------|------|
| DPO | [Name] | _________ | _____ |
| Legal Counsel | [Name] | _________ | _____ |
| CTO | [Name] | _________ | _____ |

**Next Review Date:** January 15, 2027
