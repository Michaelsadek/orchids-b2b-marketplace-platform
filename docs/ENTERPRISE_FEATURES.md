# Enterprise Features Documentation

**Teleport B2B Import-Export Marketplace**  
**Version: 2.0.0**

---

## Overview

This document describes the enterprise-grade features added to the Teleport platform to support:
- Real, legally registered company verification
- Per-order document collection workflows
- Trade type restrictions (Import/Export/Both)
- Trust and risk scoring
- Shipment milestone tracking with escrow control
- Dispute resolution center
- Auto-generated trade documents

All features maintain compliance with existing security controls (OWASP ASVS Level 2, OWASP API Security Top 10, GDPR, ISO/IEC 27001).

---

## 1. Company Legal Verification (FATF Recommendation 10)

### Purpose
Ensure only real, legally registered companies can operate on the platform by requiring mandatory legal document verification.

### Mandatory Documents
| Document Type | Description | Required |
|---------------|-------------|----------|
| `COMMERCIAL_REGISTRATION` | Commercial Registration Certificate | ✅ Yes |
| `TAX_REGISTRATION` | Tax Registration Certificate | ✅ Yes |
| `IMPORT_EXPORT_LICENSE` | Import/Export License | ✅ Yes |
| `ARTICLES_OF_INCORPORATION` | Articles of Incorporation | ✅ Yes |
| `AUTHORIZED_SIGNATORY_ID` | Authorized Signatory ID (Passport/National ID) | ✅ Yes |

### Verification Workflow
```
Upload Document → Pending → Admin Review → Verified/Rejected
```

### Enforcement Rules
| Action | Requirement |
|--------|-------------|
| Create RFQ | Company must be `VERIFIED` |
| Submit Bid | Company must be `VERIFIED` |
| Use Escrow | Company must be `VERIFIED` |
| Accept Payment | Company must be `VERIFIED` |

### API Endpoints
```
POST   /api/companies/{id}/verification/documents     - Upload document
GET    /api/companies/{id}/verification/documents     - List documents
GET    /api/companies/{id}/verification/summary       - Get verification status
GET    /api/companies/{id}/verification/missing-documents - Get missing docs
POST   /api/companies/{id}/verification/documents/{docId}/verify - Admin verify
POST   /api/companies/{id}/verification/documents/{docId}/reject - Admin reject
```

### Entities
- `CompanyDocument` - Stores legal documents with verification status
- `Company.legalVerificationStatus` - UNVERIFIED, PENDING, VERIFIED, SUSPENDED

---

## 2. Company Trade Type

### Purpose
Support companies that only import, only export, or both, with appropriate restrictions on platform actions.

### Trade Types
| Type | Can Create RFQs | Can Submit Bids | Can Import | Can Export |
|------|-----------------|-----------------|------------|------------|
| `IMPORT_ONLY` | ✅ Yes | ❌ No | ✅ Yes | ❌ No |
| `EXPORT_ONLY` | ❌ No | ✅ Yes | ❌ No | ✅ Yes |
| `IMPORT_EXPORT` | ✅ Yes | ✅ Yes | ✅ Yes | ✅ Yes |

### Business Logic
- RFQ creation requires `canImport() = true`
- Bid submission requires `canExport() = true`
- Trade type influences search ranking

---

## 3. Order Document Workflow (WTO Trade Facilitation)

### Purpose
Automatically collect all documents required by the company to process an order, supporting customs and logistics operations.

### Required Documents per Order
| Document Type | Mandatory | Reusable |
|---------------|-----------|----------|
| `USER_ID_DOCUMENT` | ✅ Yes | ✅ Yes |
| `PROFORMA_INVOICE` | ✅ Yes | ❌ No |
| `PACKING_LIST` | ✅ Yes | ❌ No |
| `END_USE_DECLARATION` | ✅ Yes | ❌ No |
| `POWER_OF_ATTORNEY` | ❌ No | ✅ Yes |

### Document Workflow
```
Order Created → Document Checklist Initialized → Upload/Reuse → Verify → Complete
```

### Progression Rules
- Orders cannot proceed to `SHIPPED` status until all mandatory documents are `VERIFIED`
- Documents are encrypted at rest (`is_encrypted = true`)
- Document access is logged for GDPR compliance

### API Endpoints
```
GET    /api/orders/{id}/documents/checklist        - Get document checklist
GET    /api/orders/{id}/documents/can-proceed      - Check if can ship
POST   /api/orders/{id}/documents                  - Upload document
POST   /api/orders/{id}/documents/reuse            - Reuse previous document
GET    /api/orders/{id}/documents/reusable         - Get reusable docs
POST   /api/orders/{id}/documents/{docId}/verify   - Admin verify
POST   /api/orders/{id}/documents/{docId}/reject   - Admin reject
```

### Entities
- `Order` - Transaction record linking RFQ and Bid
- `OrderDocument` - Per-order document tracking

---

## 4. Shipment Milestones & Escrow Control (ICC Incoterms 2020)

### Purpose
Track shipment progress through defined milestones and control escrow release based on proof documentation.

### Milestones
| Milestone | Proof Required | Escrow Release |
|-----------|----------------|----------------|
| `ORDER_CONFIRMED` | No | 0% |
| `PAYMENT_RECEIVED` | No | 0% |
| `GOODS_READY` | Photo | 20% |
| `SHIPPED` | Bill of Lading | 30% |
| `CUSTOMS_CLEARED` | Customs Document | 20% |
| `DELIVERED` | Proof of Delivery | 20% |
| `ACCEPTED_BY_BUYER` | No | 10% |

### Escrow Release Rules
1. **Standard Release**: Requires milestone completion with proof
2. **Admin Override**: Requires dual control (two admins)
3. **All releases logged** for audit trail

### Dual Control for Overrides
```
Flow: First Admin Initiates → Pending Second → Second Admin Approves → Execute
Expiry: 24-72 hours depending on operation type
```

### API Endpoints
```
GET    /api/shipments/{id}/milestones               - Get progress
GET    /api/shipments/{id}/milestones/next          - Get next pending
POST   /api/shipments/{id}/milestones/{mId}/complete - Complete milestone
POST   /api/shipments/{id}/milestones/{mId}/skip    - Admin skip
POST   /api/shipments/{id}/milestones/{mId}/escrow/approve  - Approve release
POST   /api/shipments/{id}/milestones/{mId}/escrow/override - Initiate override
POST   /api/shipments/{id}/milestones/escrow/override/{aId}/approve - Second approval
```

### Entities
- `ShipmentMilestone` - Milestone tracking
- `DualControlApproval` - Four-eyes principle for sensitive operations

---

## 5. Trust & Risk Scoring (OECD Digital Trust)

### Purpose
Implement trust scoring to incentivize good behavior and reduce risk.

### Score Factors
| Factor | Score Impact |
|--------|--------------|
| Document verified | +10 |
| Document rejected | -5 |
| Transaction completed | +5 |
| Transaction cancelled | -2 |
| Dispute opened | -10 |
| Dispute won | +5 |
| Dispute lost | -20 |
| On-time delivery | +3 |
| Late delivery | -5 |
| Compliance violation | -25 |

### Trust Tiers
| Tier | Score Range | Platform Fee | Escrow Hold |
|------|-------------|--------------|-------------|
| New | 0-29 | 3.0% | 14 days |
| Bronze | 30-49 | 2.5% | 10 days |
| Silver | 50-69 | 2.0% | 7 days |
| Gold | 70-84 | 1.5% | 5 days |
| Platinum | 85-100 | 1.0% | 3 days |

### Usage
- **Search Ranking**: Higher trust = higher visibility
- **Transaction Limits**: Tier-based limits
- **Escrow Duration**: Shorter holds for trusted companies

---

## 6. Auto-Generated Trade Documents (ITC Standards)

### Purpose
Generate professional trade documents from verified order data to support monetization and compliance.

### Available Documents
| Document | Description | Tier |
|----------|-------------|------|
| Proforma Invoice | Pre-shipment quotation | Free (Draft) |
| Commercial Invoice | Official sales invoice | Pro |
| Packing List | Shipment contents list | Pro |
| Certificate of Origin | Country of manufacture (Draft) | Pro |

### Document Features
- Data from verified sources only
- Draft watermark on free tier
- PDF export (future)
- Versioned with data snapshot

### API Endpoints
```
GET /api/orders/{id}/trade-documents/proforma-invoice
GET /api/orders/{id}/trade-documents/commercial-invoice
GET /api/orders/{id}/trade-documents/packing-list
GET /api/orders/{id}/trade-documents/certificate-of-origin
GET /api/orders/{id}/trade-documents/all
```

---

## 7. Security & Compliance

### Preserved Controls
| Control | Status |
|---------|--------|
| JWT Authentication | ✅ Active |
| RBAC Authorization | ✅ Active |
| Rate Limiting | ✅ Active |
| Input Sanitization | ✅ Active |
| Audit Logging | ✅ Active (+new actions) |
| Field-Level Encryption | ✅ Active |
| GDPR Rights | ✅ Active |

### New Audit Actions
```
COMPANY_DOCUMENT_UPLOADED
COMPANY_DOCUMENT_VERIFIED
COMPANY_DOCUMENT_REJECTED
ORDER_DOCUMENT_UPLOADED
ORDER_DOCUMENT_VERIFIED
ORDER_DOCUMENT_REJECTED
ORDER_DOCUMENT_REUSED
SHIPMENT_MILESTONE_COMPLETED
SHIPMENT_MILESTONE_SKIPPED
ESCROW_MILESTONE_RELEASED
ESCROW_OVERRIDE_INITIATED
ESCROW_OVERRIDE_COMPLETED
PROFORMA_INVOICE_GENERATED
COMMERCIAL_INVOICE_GENERATED
PACKING_LIST_GENERATED
COO_DRAFT_GENERATED
```

### Document Access Logging
All document access is logged in `document_access_log` table with:
- User ID
- Access type (VIEW, DOWNLOAD, SHARE, VERIFY, REJECT)
- Timestamp
- IP address
- User agent

---

## 8. Database Migration

### Migration File
`V2_0_0__enterprise_features.sql`

### New Tables
| Table | Purpose |
|-------|---------|
| `company_documents` | Company legal documents |
| `orders` | Transaction records |
| `order_documents` | Per-order documents |
| `shipment_milestones` | Shipment progress tracking |
| `trust_score_history` | Trust score audit trail |
| `dual_control_approvals` | Four-eyes approvals |
| `dispute_evidence` | Dispute evidence uploads |
| `dispute_timeline` | Dispute action history |
| `generated_documents` | Auto-generated documents |
| `document_access_log` | Document access audit |
| `subscription_tiers` | Subscription plans |

### Modified Tables
- `companies` - Added `trade_type`, `legal_verification_status`, trust fields

---

## 9. Regulatory Compliance

| Regulation | Implementation |
|------------|----------------|
| FATF Recommendation 10 | Company verification, beneficial owners |
| WTO Trade Facilitation | Order document workflow |
| ICC Incoterms 2020 | Shipment milestones, escrow control |
| OECD Digital Trust | Trust scoring |
| GDPR | Data access logging, document encryption |
| UNCITRAL ODR | Dispute resolution center |

---

## 10. API Summary

### New Endpoints
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/companies/{id}/verification/documents` | Upload company doc |
| GET | `/api/companies/{id}/verification/summary` | Verification status |
| GET | `/api/orders/{id}/documents/checklist` | Document checklist |
| POST | `/api/orders/{id}/documents` | Upload order doc |
| GET | `/api/shipments/{id}/milestones` | Milestone progress |
| POST | `/api/shipments/{id}/milestones/{mId}/complete` | Complete milestone |
| GET | `/api/orders/{id}/trade-documents/all` | Generate all docs |

---

*Document Version: 1.0*  
*Created: January 21, 2026*
