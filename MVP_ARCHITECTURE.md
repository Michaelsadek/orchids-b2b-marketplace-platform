# Teleport MVP Architecture

## 1. System Overview
Teleport is a localized B2B marketplace facilitating import/export with a focus on trust, compliance, and secure payments.
The system is built as a monolith-first architecture for MVP, designed to be split into microservices (Auth, RFQ, Payments) post-GA.

## 2. Technology Stack
- **Backend**: Java 21, Spring Boot 3.2
- **Frontend**: Next.js 14 (App Router), TypeScript, Tailwind CSS
- **Database**: MySQL 8.0 (Relational Data + JSON support)
- **Caching**: Redis (Session, Rate Limiting)
- **Search**: MySQL Fulltext (MVP) -> ElasticSearch (Post-GA)
- **Payments**: Stripe Connect (Express/Standard)

## 3. Core Modules

### 3.1 Authentication & Security (`com.teleport.marketplace.security`)
- **JWT-based Auth**: `JwtTokenProvider` issues Access (15m) and Refresh (7d) tokens.
- **Refresh Token Rotation**: Stored in HttpOnly Secure Cookies.
- **RBAC**: `Role` enum (ADMIN, IMPORTER, EXPORTER, SHIPPING).
- **Rate Limiting**: Custom `@RateLimit` annotation + Redis/In-memory backing.
- **Input Sanitization**: `InputSanitizationFilter` prevents XSS/Injection.

### 3.2 Authorization Model
- **Dual-Layer Security**:
  1. **RBAC**: `@PreAuthorize("hasRole('IMPORTER')")`
  2. **Ownership**: `@PreAuthorize("@resourceAccessEvaluator.canAccessRFQ(authentication, #id)")`
- **ResourceAccessEvaluator**: Centralized logic to verify if User X owns Resource Y.
- **IDOR Prevention**: NO ID is accessed without an ownership check.

### 3.3 RFQ System (`com.teleport.marketplace.service.RFQService`)
- Handles `RFQ` creation, bidding (`RFQBid`), and lifecycle (OPEN -> NEGOTIATION -> ACCEPTED).
- **Privacy**: Bids are hidden from other sellers.
- **Auditing**: All status changes trigger `AuditLog` events.

### 3.4 Payments & Escrow (`com.teleport.marketplace.service.StripeService`)
- **Escrow Model**: Funds are held in Stripe Connect platform account until milestones are met.
- **PaymentMilestone**: Granular release of funds (e.g., 30% Deposit, 70% Delivery).
- **Webhooks**: `StripeController` verifies signatures and updates `EscrowPayment` status asynchronously.

## 4. Database Schema (Key Tables)
- `users`, `companies`: Identity and Business profiles.
- `rfqs`, `rfq_bids`: Core marketplace transactions.
- `escrow_payments`, `payment_milestones`: Financial state machine.
- `audit_logs`: Immutable record of sensitive actions.
- `documents`: Secure file references.

## 5. Security Enforcements
1. **Never Trust Input**: All DTOs use `@Valid` with strict regex.
2. **Fail Closed**: Security checks deny by default.
3. **Audit Everything**: `AuditAspect` intercepts critical methods.
4. **Secrets Management**: No hardcoded keys; loaded from env vars.

## 6. GA Readiness State
- **Architecture**: ✅ Modular Monolith (Ready for scaling).
- **Security**: ✅ High (Audited, Rate-limited, IDOR-proof).
- **Observability**: ⚠️ Partial (Logs compliant, Metrics basic).
- **Compliance**: ⚠️ GDPR/AML policies implemented in code, pending legal review.

This architecture serves as the foundation for the "Controlled GA" launch.
