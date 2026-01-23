# Data Processing Agreement (DPA)

**Between Data Controller and Data Processor**

**Effective Date:** January 20, 2026  
**Version:** 1.0

---

## Parties

**Data Controller ("Controller"):**  
[Customer Name]  
[Customer Address]  
("Customer")

**Data Processor ("Processor"):**  
Teleport Technologies Ltd.  
[Address]  
("Teleport")

---

## Recitals

WHEREAS:

A. The Controller has engaged the Processor to provide B2B marketplace services ("Services") as described in the Terms of Service.

B. In the course of providing Services, the Processor will process personal data on behalf of the Controller.

C. The parties wish to ensure compliance with the General Data Protection Regulation (EU) 2016/679 ("GDPR"), specifically Article 28.

D. This Data Processing Agreement ("DPA") sets out the terms of such processing.

NOW THEREFORE, the parties agree as follows:

---

## 1. Definitions

| Term | Definition |
|------|------------|
| **"Data Protection Laws"** | GDPR, UK GDPR, and all applicable data protection legislation |
| **"Personal Data"** | Any information relating to an identified or identifiable natural person processed under this Agreement |
| **"Processing"** | Any operation performed on Personal Data (collection, storage, use, disclosure, deletion) |
| **"Data Subject"** | An identified or identifiable natural person whose Personal Data is processed |
| **"Sub-processor"** | Any third party engaged by the Processor to process Personal Data |
| **"Security Breach"** | Any accidental or unlawful destruction, loss, alteration, unauthorized disclosure of, or access to, Personal Data |

---

## 2. Scope of Processing

### 2.1 Subject Matter

The Processor will process Personal Data to provide the Services described in the Terms of Service, including:
- Account management and authentication
- Transaction facilitation (RFQs, bids, escrow)
- Payment processing coordination
- Document storage and sharing
- Communication services
- Analytics and reporting

### 2.2 Duration

Processing will continue for the duration of the Terms of Service agreement, plus any retention periods required by law.

### 2.3 Categories of Data Subjects

- Employees and representatives of the Controller
- Employees and representatives of Controller's customers
- Employees and representatives of Controller's suppliers

### 2.4 Types of Personal Data

| Category | Examples |
|----------|----------|
| **Identity Data** | Name, job title, employee ID |
| **Contact Data** | Email address, phone number, business address |
| **Account Data** | Username, hashed password, preferences |
| **Transaction Data** | RFQs, bids, order details, payment references |
| **Communication Data** | Messages, support tickets |
| **Technical Data** | IP address, device ID, logs |

### 2.5 Special Categories of Data

No special categories of personal data (as defined in GDPR Article 9) shall be processed unless expressly agreed in writing.

---

## 3. Processor Obligations

### 3.1 Processing Instructions (GDPR Art. 28(3)(a))

The Processor shall:
- Process Personal Data only on documented instructions from the Controller
- Inform the Controller if an instruction infringes Data Protection Laws
- Not process Personal Data for any purpose other than providing the Services

### 3.2 Confidentiality (GDPR Art. 28(3)(b))

The Processor shall:
- Ensure all personnel processing Personal Data are bound by confidentiality obligations
- Limit access to Personal Data to personnel who need access
- Maintain confidentiality obligations that survive termination

### 3.3 Security Measures (GDPR Art. 28(3)(c) & Art. 32)

The Processor shall implement appropriate technical and organizational measures:

**Technical Measures:**
| Control | Implementation |
|---------|----------------|
| Encryption in Transit | TLS 1.3 for all connections |
| Encryption at Rest | AES-256-GCM for sensitive data |
| Access Control | RBAC + ownership-based authorization |
| Authentication | JWT with refresh token rotation |
| Password Security | BCrypt (cost factor 12) |
| Rate Limiting | Per-IP and per-user limits |
| Input Validation | DTO validation + sanitization |
| Audit Logging | Immutable logs of all access |

**Organizational Measures:**
- Background checks for personnel with data access
- Security awareness training
- Access reviews and least privilege
- Incident response procedures
- Business continuity plans

### 3.4 Sub-processors (GDPR Art. 28(3)(d))

The Processor shall:
- Not engage Sub-processors without prior written authorization
- Maintain a list of approved Sub-processors (Annex A)
- Notify Controller of any intended changes to Sub-processors
- Impose equivalent data protection obligations on Sub-processors
- Remain liable for Sub-processor compliance

**Current Sub-processors (Annex A):**

| Sub-processor | Service | Location | Safeguards |
|---------------|---------|----------|------------|
| AWS/GCP | Cloud Infrastructure | EU/US | SCCs, SOC 2 Type II |
| Stripe | Payment Processing | US | SCCs, PCI DSS |
| [KYC Provider] | Identity Verification | EU | DPA, GDPR compliant |

### 3.5 Data Subject Rights (GDPR Art. 28(3)(e))

The Processor shall assist the Controller in responding to Data Subject requests:
- Provide data export functionality (`GdprComplianceService.exportUserData()`)
- Support data deletion requests (`GdprComplianceService.deleteUserData()`)
- Facilitate access requests within 30 days
- Implement data rectification capabilities

### 3.6 Security and Breach Notification (GDPR Art. 28(3)(f) & Art. 33-34)

The Processor shall:
- Assist Controller in ensuring compliance with security obligations
- Notify Controller of any Security Breach without undue delay (within 24 hours)
- Provide sufficient information for Controller to meet its notification obligations
- Document all breaches and remediation actions

**Breach Notification Content:**
1. Nature of the breach
2. Categories and approximate number of affected Data Subjects
3. Categories and approximate number of affected Personal Data records
4. Contact point for further information
5. Likely consequences
6. Measures taken or proposed to address the breach

### 3.7 DPIAs and Prior Consultation (GDPR Art. 28(3)(f))

The Processor shall:
- Assist Controller with Data Protection Impact Assessments
- Provide information necessary for regulatory consultations

### 3.8 Deletion and Return (GDPR Art. 28(3)(g))

Upon termination:
- Delete or return all Personal Data at Controller's choice
- Delete existing copies unless storage is required by law
- Provide certification of deletion upon request

### 3.9 Audit Rights (GDPR Art. 28(3)(h))

The Processor shall:
- Make available all information necessary to demonstrate compliance
- Allow for and contribute to audits conducted by Controller or auditor
- Provide audit reports upon request (e.g., SOC 2 Type II)

---

## 4. Controller Obligations

The Controller shall:
- Ensure lawful basis for processing
- Comply with transparency and notification requirements
- Respond to Data Subject requests (with Processor assistance)
- Provide documented processing instructions
- Ensure accuracy of Personal Data provided

---

## 5. International Transfers

### 5.1 Transfer Mechanisms

Personal Data transfers outside the EEA/UK shall be protected by:
1. **Adequacy Decision:** Transfers to countries with adequate protection
2. **Standard Contractual Clauses:** EU Commission-approved SCCs (Module 2: Controller to Processor)
3. **UK IDTA:** For UK-related transfers
4. **Binding Corporate Rules:** Where applicable

### 5.2 SCCs Incorporation

The Standard Contractual Clauses (Commission Implementing Decision (EU) 2021/914) are incorporated by reference:
- Module 2 (Controller to Processor) applies
- See Annex I-III for transfer details

### 5.3 Transfer Impact Assessments

The Processor shall:
- Conduct transfer impact assessments as required
- Implement supplementary measures when necessary
- Notify Controller of any legal requirements affecting transfers

---

## 6. Liability and Indemnification

### 6.1 Processor Liability

The Processor is liable for damage caused by processing that:
- Does not comply with GDPR obligations specific to processors
- Acts outside or contrary to Controller's lawful instructions

### 6.2 Controller Liability

The Controller is liable for damage caused by processing that violates GDPR.

### 6.3 Indemnification

Each party shall indemnify the other for damages arising from its breach of this DPA or Data Protection Laws.

### 6.4 Limitations

Liability is subject to the limitations in the Terms of Service, except liability cannot be limited for:
- Intentional misconduct
- Gross negligence
- Regulatory fines directly attributable to a party's breach

---

## 7. Term and Termination

### 7.1 Term

This DPA is effective upon execution and continues for the duration of the Terms of Service.

### 7.2 Termination

This DPA terminates when:
- The Terms of Service terminates
- All Personal Data is deleted or returned
- Required retention periods expire

### 7.3 Survival

Provisions relating to confidentiality, liability, and data deletion survive termination.

---

## 8. General Provisions

### 8.1 Entire Agreement

This DPA, together with the Terms of Service and Privacy Policy, constitutes the complete agreement regarding data processing.

### 8.2 Amendments

Amendments must be in writing and signed by both parties, except the Processor may update security measures unilaterally if equivalent or better protection is maintained.

### 8.3 Governing Law

This DPA is governed by the laws of [Jurisdiction], and for EU data, supplemented by GDPR.

### 8.4 Severability

Invalid provisions shall be replaced with valid provisions achieving the same purpose.

### 8.5 Conflict

In case of conflict, the order of precedence is: This DPA → SCCs → Terms of Service.

---

## Annex I: Processing Details

**A. List of Parties**

Controller: [Customer]  
Processor: Teleport Technologies Ltd.

**B. Description of Processing**

| Element | Description |
|---------|-------------|
| Subject Matter | B2B marketplace services |
| Duration | Per Terms of Service |
| Nature | Account, transaction, and document processing |
| Purpose | Facilitate trade between businesses |
| Data Categories | Identity, contact, transaction, technical data |
| Data Subjects | Business representatives and employees |

**C. Competent Supervisory Authority**

[Relevant Data Protection Authority]

---

## Annex II: Technical and Organizational Measures

See Section 3.3 of this DPA.

Detailed security documentation available upon request under NDA.

---

## Annex III: Sub-processors

See Section 3.4 of this DPA.

Current list maintained at: https://teleport.io/legal/subprocessors

---

## Signature

**Controller:**

Name: _________________________  
Title: _________________________  
Date: _________________________  
Signature: _________________________

**Processor (Teleport Technologies Ltd.):**

Name: _________________________  
Title: _________________________  
Date: _________________________  
Signature: _________________________

---

*This Data Processing Agreement is provided as a foundation for legal review. Final version should be reviewed and approved by qualified legal counsel before execution.*
