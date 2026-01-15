# Security & Scalability Strategy

## 🔐 Security Review Checklist

### 1. Authentication & Authorization
- [x] JWT with RS256/HS256 signing
- [x] Role-Based Access Control (RBAC) enforced at Controller level
- [x] Password hashing with BCrypt (Cost factor 12+)
- [x] Rate limiting on Auth endpoints (Login/Signup)

### 2. Document & File Security
- [x] Strict MIME type validation (Magic bytes, not extension)
- [x] Virus scanning hook in `DocumentService`
- [x] No public access to document paths (Signed URLs for S3)
- [x] Documents linked to specific verified owners

### 3. Fraud Prevention
- [x] Device fingerprinting and IP tracking
- [x] Risk scoring based on country of origin and transaction volume
- [x] Automated suspension for high-risk flags
- [x] Immutable audit logs for all sensitive actions

### 4. Database Security
- [x] Parameterized queries (Spring Data JPA) to prevent SQL Injection
- [x] Encryption at rest for sensitive PII (ID numbers, Bank details)
- [x] Soft deletes for transactional data

## 🚀 Scalability Strategy

### 1. Async Processing
- **Kafka Integration**: Move heavy operations (Verification, Large file processing, Notifications) to background workers.
- **WebSocket Scaling**: Use Redis pub/sub for cross-node message delivery.

### 2. Database Optimization
- **Indexing**: High-cardinality columns (email, stripe_id, rfq_status) are indexed.
- **Read/Write Splitting**: Use replicas for marketplace search queries.

### 3. Caching Strategy
- **Redis**: Cache RFQ search results and verified user metadata.
- **CDN**: Serve frontend assets and public media through Global CDN.

## ⚠️ Failure Scenarios & Edge Cases

| Scenario | Mitigation |
|----------|------------|
| Stripe Webhook Failure | Idempotent webhook handling with retry logic & manual reconciliation tool. |
| Verification Backlog | Automated pre-screening (OCR) and high-priority queues for vetted companies. |
| Fraudulent Chargeback | Escrow funds held in platform account; dispute resolved via manual audit logs. |
| High Traffic (RFQ spikes) | Horizontal pod autoscaling based on CPU/Request count. |

## 🛠️ Pen-Test Considerations
1. **Broken Access Control**: Testing if Exporters can view other Exporters' private bids.
2. **Insecure Direct Object References (IDOR)**: Testing `/api/documents/{id}` for unauthorized access.
3. **SSRF**: Validating website URLs provided during KYB to prevent internal scanning.
