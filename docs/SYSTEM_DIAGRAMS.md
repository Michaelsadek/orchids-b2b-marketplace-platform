# B2B Marketplace System Architecture

## ERD (Textual Representation)

```mermaid
erDiagram
    USER ||--o| COMPANY : "has (if role=COMPANY)"
    USER ||--o| INDIVIDUAL_PROFILE : "has (if role=INDIVIDUAL)"
    USER ||--o{ DOCUMENT : "owns"
    USER ||--o{ RFQ : "creates"
    USER ||--o{ BID : "places"
    USER ||--o{ ESCROW_TRANSACTION : "involved as buyer/seller"
    USER ||--o{ AUDIT_LOG : "triggers"
    USER ||--o{ FRAUD_FLAG : "associated with"

    RFQ ||--o{ BID : "has"
    RFQ ||--o| ESCROW_TRANSACTION : "results in"
    
    BID ||--o| ESCROW_TRANSACTION : "accepted in"
    
    ESCROW_TRANSACTION ||--o| SHIPMENT : "has"
    ESCROW_TRANSACTION ||--o| DISPUTE : "can have"
```

## System Architecture Diagram (ASCII)

```text
+-------------------------------------------------------------+
|                      CLIENT LAYER                           |
|  +----------------+    +----------------+    +------------+  |
|  |  React/Next.js  |    |  Mobile Apps   |    | Admin Panel|  |
|  +--------+-------+    +--------+-------+    +------+-----+  |
+-----------|---------------------|-------------------|-------+
            |                     |                   |
            |            HTTPS / WebSockets           |
            v                     v                   v
+-------------------------------------------------------------+
|                      API GATEWAY / SECURITY                 |
|  +-------------------------------------------------------+  |
|  |  Spring Security (JWT, OAuth2, Rate Limiting)         |  |
|  +-------------------------------------------------------+  |
+-----------|-------------------------------------------------+
            |
            v
+-------------------------------------------------------------+
|                      SERVICE LAYER (Spring Boot)            |
|  +------------+  +------------+  +------------+  +--------+ |
|  | Auth Serv. |  | KYC/B Serv.|  | Escrow Ser.|  | Fraud  | |
|  +------------+  +------------+  +------------+  +--------+ |
|  +------------+  +------------+  +------------+  +--------+ |
|  | RFQ Serv.  |  | Bid Serv.  |  | Doc. Serv. |  | Audit  | |
|  +------------+  +------------+  +------------+  +--------+ |
+-----------|-----------------------------------------|-------+
            |                                         |
            v                                         v
+-----------------------+               +-----------------------+
|   DATABASE (MySQL)    |               |   EXTERNAL SERVICES   |
|  +-----------------+  |               |  +-----------------+  |
|  | Users, Companies|  |               |  | Stripe API      |  |
|  | RFQs, Escrows   |  |               |  +-----------------+  |
|  +-----------------+  |               |  +-----------------+  |
|                       |               |  | S3/Object Stor. |  |
+-----------------------+               +-----------------------+
```

## Escrow State Machine

```text
[ PENDING ] --> (Payment Created) --> [ FUNDED ]
                                          |
                                          v
[ DISPUTED ] <--- (Dispute Raised) --- [ IN_TRANSIT ] <--- (Goods Shipped)
     |                                    |
     |                                    v
     +-------> [ RELEASED ] <--- (Buyer Confirms / Admin Rules)
     |
     +-------> [ REFUNDED ] <--- (Admin Rules)
```

## Fraud Detection Workflow

1. **Onboarding**: IP & Device Fingerprinting.
2. **KYC/B**: Document validation & Liveness check.
3. **Behavioral Analysis**: Unusual transaction patterns or volume spikes.
4. **Risk Scoring**: Aggregate score determines if manual review is needed.
5. **Enforcement**: Automatic blocking or transaction caps for high-risk scores.
