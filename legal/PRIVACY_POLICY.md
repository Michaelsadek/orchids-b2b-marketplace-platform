# Privacy Policy

**Teleport B2B Import-Export Marketplace**

**Effective Date:** January 20, 2026  
**Last Updated:** January 20, 2026  
**Version:** 1.0

---

## 1. Introduction

Teleport Technologies Ltd. ("Teleport", "we", "us", or "our") operates the Teleport B2B Import-Export Marketplace platform (the "Platform"). This Privacy Policy explains how we collect, use, disclose, and safeguard your personal data when you use our Platform.

This Privacy Policy is designed to comply with the **General Data Protection Regulation (EU) 2016/679 ("GDPR")**, the **UK Data Protection Act 2018**, and other applicable data protection laws.

**Data Controller:**  
Teleport Technologies Ltd.  
[Address to be inserted]  
Email: privacy@teleport.io  
Data Protection Officer: dpo@teleport.io

---

## 2. Data We Collect

### 2.1 Information You Provide

| Data Category | Examples | Legal Basis (GDPR Art. 6) | Retention |
|---------------|----------|---------------------------|-----------|
| **Account Data** | Name, email, password (hashed), phone number | Contract performance (Art. 6(1)(b)) | Account lifetime + 7 years |
| **Business Data** | Company name, registration number, address, tax ID | Contract performance (Art. 6(1)(b)) | Account lifetime + 7 years |
| **KYC/KYB Data** | Passport/ID copies, business licenses, beneficial owner information | Legal obligation (Art. 6(1)(c)) | 7 years after relationship ends |
| **Transaction Data** | RFQs, bids, payment amounts, shipment details | Contract performance (Art. 6(1)(b)) | 7 years (financial records) |
| **Communication Data** | Messages, support tickets, email correspondence | Legitimate interest (Art. 6(1)(f)) | 3 years |
| **Documents** | Invoices, contracts, certificates uploaded | Contract performance (Art. 6(1)(b)) | 7 years |

### 2.2 Information We Collect Automatically

| Data Category | Examples | Legal Basis | Retention |
|---------------|----------|-------------|-----------|
| **Device Data** | IP address, browser type, device fingerprint | Legitimate interest (Art. 6(1)(f)) | 90 days |
| **Usage Data** | Pages visited, features used, click patterns | Legitimate interest (Art. 6(1)(f)) | 90 days |
| **Security Logs** | Login attempts, access denials, security events | Legal obligation / Legitimate interest | 1 year |
| **Audit Logs** | All actions on sensitive data | Legal obligation (Art. 6(1)(c)) | 7 years |

### 2.3 Information from Third Parties

| Source | Data | Purpose |
|--------|------|---------|
| **KYC/KYB Providers** | Verification status, risk scores | Identity verification |
| **Payment Processors (Stripe)** | Payment status, payout details (no card numbers) | Transaction processing |
| **Sanctions Lists** | Screening results | AML compliance |

---

## 3. How We Use Your Data

We process your personal data for the following purposes:

### 3.1 Contract Performance (GDPR Art. 6(1)(b))
- Creating and managing your account
- Processing RFQs, bids, and transactions
- Facilitating escrow payments and payouts
- Providing customer support

### 3.2 Legal Obligations (GDPR Art. 6(1)(c))
- KYC/KYB verification (Anti-Money Laundering Directive)
- Financial record keeping (7 years)
- Tax reporting requirements
- Responding to lawful government requests
- Data breach notifications

### 3.3 Legitimate Interests (GDPR Art. 6(1)(f))
- Platform security and fraud prevention
- Improving our services and user experience
- Analytics and performance monitoring
- Enforcing our Terms of Service

### 3.4 Consent (GDPR Art. 6(1)(a))
- Marketing communications (opt-in only)
- Non-essential cookies
- Processing of special category data (if any)

---

## 4. Data Sharing and Disclosure

### 4.1 Categories of Recipients

| Recipient | Purpose | Safeguards |
|-----------|---------|------------|
| **Counterparties** | Buyers see seller details for transactions | Only transaction-relevant data |
| **Payment Processors** | Stripe for payment processing | PCI DSS compliant, SCCs in place |
| **Cloud Infrastructure** | AWS/GCP for hosting | SOC 2 Type II, SCCs/DPAs |
| **KYC/KYB Providers** | Identity and business verification | DPAs, EU/UK providers preferred |
| **Shipping Partners** | Logistics coordination | Limited to shipment data only |
| **Legal Authorities** | When required by law | Only upon valid legal request |

### 4.2 International Data Transfers

When we transfer personal data outside the European Economic Area (EEA) or UK, we ensure appropriate safeguards are in place:

- **Standard Contractual Clauses (SCCs)** approved by the European Commission
- **UK International Data Transfer Agreement (IDTA)** for UK transfers
- **Adequacy decisions** where applicable
- **Binding Corporate Rules** for intra-group transfers

---

## 5. Your Rights Under GDPR

You have the following rights regarding your personal data:

| Right | Description | How to Exercise | Response Time |
|-------|-------------|-----------------|---------------|
| **Access (Art. 15)** | Obtain a copy of your personal data | Account Settings → Data Export | 30 days |
| **Rectification (Art. 16)** | Correct inaccurate data | Account Settings or contact support | 30 days |
| **Erasure (Art. 17)** | Request deletion ("Right to be Forgotten") | Account Settings → Delete Account | 30 days |
| **Restriction (Art. 18)** | Limit processing of your data | Contact dpo@teleport.io | 30 days |
| **Portability (Art. 20)** | Receive data in machine-readable format | Account Settings → Data Export (JSON) | 30 days |
| **Object (Art. 21)** | Object to processing based on legitimate interest | Contact dpo@teleport.io | 30 days |
| **Withdraw Consent (Art. 7)** | Withdraw previously given consent | Account Settings → Preferences | Immediate |
| **Automated Decisions (Art. 22)** | Not be subject to solely automated decisions | Contact dpo@teleport.io | 30 days |

### 5.1 How to Exercise Your Rights

**Self-Service:**  
Most rights can be exercised through your Account Settings at https://app.teleport.io/settings/privacy

**Contact Us:**  
- Email: privacy@teleport.io
- Mail: [Address to be inserted]

**Supervisory Authority:**  
You have the right to lodge a complaint with your local data protection authority:
- **EU:** Your national Data Protection Authority
- **UK:** Information Commissioner's Office (ICO) - https://ico.org.uk

### 5.2 Technical Implementation

| Right | System Control | Implementation |
|-------|----------------|----------------|
| Access | `GdprComplianceService.exportUserData()` | JSON export of all user data |
| Erasure | `GdprComplianceService.deleteUserData()` | Anonymization preserving legal records |
| Portability | `GdprComplianceService.exportUserData()` | Structured JSON format |
| Restriction | User `isActive` flag | Processing limited to storage only |

---

## 6. Data Security (GDPR Art. 32)

We implement appropriate technical and organizational measures to protect your personal data:

### 6.1 Technical Measures

| Control | Implementation |
|---------|----------------|
| **Encryption in Transit** | TLS 1.3 for all connections |
| **Encryption at Rest** | AES-256-GCM for sensitive fields |
| **Password Security** | BCrypt (cost factor 12) |
| **Access Control** | Role-based (RBAC) + Ownership validation |
| **Input Validation** | DTO validation + sanitization filters |
| **Rate Limiting** | Per-IP and per-user limits |
| **Audit Logging** | Immutable logs of all data access |
| **Token Security** | JWT with blacklisting, refresh rotation |

### 6.2 Organizational Measures

- Background checks for employees with data access
- Mandatory security awareness training
- Need-to-know access principle
- Regular access reviews
- Incident response procedures
- Data Protection Impact Assessments (DPIAs)

---

## 7. Data Retention

We retain personal data only as long as necessary for the purposes described:

| Data Type | Retention Period | Basis |
|-----------|------------------|-------|
| Account data | Account lifetime + 7 years | Financial regulations |
| Transaction records | 7 years | Tax/accounting laws |
| KYC/KYB documents | 7 years after relationship ends | AML regulations |
| Audit logs | 7 years | Financial regulations |
| Communication logs | 3 years | Business operations |
| Security logs | 1 year | Security monitoring |
| Marketing preferences | Until consent withdrawn | GDPR Art. 7 |
| Deleted account data | Anonymized immediately | GDPR Art. 17 |

---

## 8. Data Breach Notification (GDPR Art. 33-34)

In the event of a personal data breach:

1. **Supervisory Authority Notification:** Within **72 hours** of becoming aware
2. **Data Subject Notification:** Without undue delay if high risk to rights/freedoms
3. **Documentation:** All breaches documented in breach register

---

## 9. Children's Privacy

Our Platform is intended for business users only. We do not knowingly collect personal data from individuals under 18 years of age. If we become aware of such collection, we will delete the data immediately.

---

## 10. Changes to This Policy

We may update this Privacy Policy from time to time. We will notify you of material changes by:
- Email notification to your registered address
- Prominent notice on the Platform
- Requiring re-acceptance for significant changes

---

## 11. Contact Information

**Data Protection Officer:**  
Email: dpo@teleport.io

**Privacy Inquiries:**  
Email: privacy@teleport.io

**General Support:**  
Email: support@teleport.io

---

## 12. GDPR Compliance Mapping

| GDPR Article | Requirement | Implementation |
|--------------|-------------|----------------|
| Art. 5(1)(a) | Lawfulness, fairness, transparency | Legal basis documented; this policy |
| Art. 5(1)(b) | Purpose limitation | Data used only for stated purposes |
| Art. 5(1)(c) | Data minimization | Only necessary data collected |
| Art. 5(1)(d) | Accuracy | User can update via Account Settings |
| Art. 5(1)(e) | Storage limitation | Retention policy with auto-deletion |
| Art. 5(1)(f) | Integrity and confidentiality | Encryption, access controls, auditing |
| Art. 6 | Lawful basis | Documented for each processing activity |
| Art. 7 | Consent conditions | Opt-in, withdrawable, documented |
| Art. 13-14 | Transparency | This Privacy Policy |
| Art. 15 | Right of access | `GdprComplianceService.exportUserData()` |
| Art. 16 | Right to rectification | Account Settings + support |
| Art. 17 | Right to erasure | `GdprComplianceService.deleteUserData()` |
| Art. 18 | Right to restriction | User deactivation feature |
| Art. 20 | Right to portability | JSON export functionality |
| Art. 21 | Right to object | Unsubscribe + objection process |
| Art. 25 | Data protection by design | Security-first architecture |
| Art. 30 | Records of processing | Maintained internally |
| Art. 32 | Security of processing | See Section 6 |
| Art. 33 | Breach notification (authority) | 72-hour process documented |
| Art. 34 | Breach notification (subjects) | High-risk notification process |
| Art. 35 | DPIA | Conducted for high-risk processing |

---

*This Privacy Policy is provided as a foundation for legal review. Final version should be reviewed and approved by qualified legal counsel before publication.*
