# Teleport Project Structure

## Backend Structure

```
backend/
├── src/
│   └── main/
│       ├── java/com/teleport/marketplace/
│       │   │
│       │   ├── TeleportApplication.java          # Spring Boot entry point
│       │   │
│       │   ├── config/                           # Configuration classes
│       │   │   ├── SecurityConfig.java           # Spring Security setup
│       │   │   ├── RateLimitFilter.java          # Global rate limiting config
│       │   │   ├── CacheConfig.java              # Redis/Caffeine caching
│       │   │   ├── StripeConfig.java             # Stripe API configuration
│       │   │   ├── WebSocketConfig.java          # Real-time messaging
│       │   │   ├── OpenApiConfig.java            # Swagger/OpenAPI docs
│       │   │   ├── FeatureFlagConfig.java        # Feature toggles
│       │   │   └── AsyncConfig.java              # Async processing
│       │   │
│       │   ├── controller/                       # REST API endpoints
│       │   │   ├── SecureAuthController.java     # Authentication (login/register)
│       │   │   ├── RFQController.java            # RFQ management
│       │   │   ├── SupportController.java        # Support/Compliance access
│       │   │   ├── AdminController.java          # Admin operations
│       │   │   ├── DocumentController.java       # File upload/download
│       │   │   ├── StripeController.java         # Payment webhooks
│       │   │   ├── EscrowController.java         # Escrow management
│       │   │   ├── DisputeController.java        # Dispute resolution
│       │   │   ├── KycController.java            # KYC verification
│       │   │   ├── KybController.java            # KYB verification
│       │   │   ├── ProductController.java        # Product catalog
│       │   │   ├── ShippingController.java       # Shipment tracking
│       │   │   └── PublicHealthController.java   # Health checks
│       │   │
│       │   ├── service/                          # Business logic layer
│       │   │   ├── RFQService.java               # RFQ operations
│       │   │   ├── OwnershipValidationService.java # IDOR prevention
│       │   │   ├── AuditLogService.java          # Audit trail
│       │   │   ├── SecureDocumentService.java    # Secure file handling
│       │   │   ├── StripeService.java            # Payment processing
│       │   │   ├── EscrowService.java            # Escrow state machine
│       │   │   ├── ComplianceService.java        # AML/Sanctions checks
│       │   │   ├── GdprComplianceService.java    # GDPR operations
│       │   │   ├── KycVerificationService.java   # KYC processing
│       │   │   ├── KybVerificationService.java   # KYB processing
│       │   │   ├── DisputeService.java           # Dispute handling
│       │   │   ├── TrustScoreService.java        # Reputation scoring
│       │   │   └── FraudRiskScoringService.java  # Fraud detection
│       │   │
│       │   ├── security/                         # Security components
│       │   │   ├── JwtTokenProvider.java         # JWT generation/validation
│       │   │   ├── JwtAuthenticationFilter.java  # JWT processing filter
│       │   │   ├── RateLimitingFilter.java       # Request rate limiting
│       │   │   ├── InputSanitizationFilter.java  # XSS/SQLi prevention
│       │   │   ├── ResourceAccessEvaluator.java  # SpEL authorization
│       │   │   ├── OwnershipValidationService.java # Ownership checks
│       │   │   ├── FraudDetectionService.java    # Fraud scoring
│       │   │   ├── EncryptionService.java        # Data encryption
│       │   │   ├── KeyManagementService.java     # Key rotation
│       │   │   ├── RateLimit.java                # Rate limit annotation
│       │   │   ├── RateLimitAspect.java          # Rate limit enforcement
│       │   │   ├── Auditable.java                # Audit annotation
│       │   │   ├── AuditAspect.java              # Audit enforcement
│       │   │   ├── UserDetailsImpl.java          # Spring Security user
│       │   │   └── UserDetailsServiceImpl.java   # User loading
│       │   │
│       │   ├── entity/                           # JPA entities
│       │   │   ├── User.java                     # User account
│       │   │   ├── Role.java                     # User roles enum
│       │   │   ├── Company.java                  # Business entity
│       │   │   ├── RFQ.java                      # Request for Quotation
│       │   │   ├── Bid.java                      # RFQ response
│       │   │   ├── EscrowPayment.java            # Payment escrow
│       │   │   ├── PaymentMilestone.java         # Payment stages
│       │   │   ├── Document.java                 # File metadata
│       │   │   ├── Shipment.java                 # Logistics tracking
│       │   │   ├── Dispute.java                  # Dispute record
│       │   │   ├── AuditLog.java                 # Audit entry
│       │   │   ├── SecurityEvent.java            # Security incidents
│       │   │   └── VerificationDocument.java     # KYC/KYB docs
│       │   │
│       │   ├── repository/                       # Data access layer
│       │   │   ├── UserRepository.java
│       │   │   ├── RFQRepository.java
│       │   │   ├── BidRepository.java
│       │   │   ├── EscrowPaymentRepository.java
│       │   │   ├── DocumentRepository.java
│       │   │   ├── AuditLogRepository.java
│       │   │   └── ... (other repositories)
│       │   │
│       │   ├── dto/                              # Data transfer objects
│       │   │   ├── ApiResponse.java              # Standard API response
│       │   │   ├── PageResponse.java             # Paginated response
│       │   │   ├── RFQDTO.java                   # RFQ request/response
│       │   │   ├── AuthDTO.java                  # Auth request/response
│       │   │   ├── EscrowDTO.java                # Payment DTOs
│       │   │   ├── UserDTO.java                  # User DTOs
│       │   │   └── ... (other DTOs)
│       │   │
│       │   ├── exception/                        # Exception handling
│       │   │   ├── BadRequestException.java
│       │   │   ├── ResourceNotFoundException.java
│       │   │   ├── ForbiddenException.java
│       │   │   └── GlobalExceptionHandler.java
│       │   │
│       │   └── messaging/                        # WebSocket/async
│       │       ├── NotificationService.java
│       │       └── WebSocketHandler.java
│       │
│       └── resources/
│           ├── application.properties            # App configuration
│           ├── schema.sql                        # Database schema
│           └── static/                           # Static frontend assets
│
├── pom.xml                                       # Maven dependencies
└── .env.production.template                      # Environment template

## Frontend Structure

```
frontend/
├── src/
│   ├── app/                                      # Next.js App Router
│   │   ├── (auth)/                               # Auth pages group
│   │   │   ├── login/page.tsx                    # Login page
│   │   │   └── register/page.tsx                 # Registration page
│   │   │
│   │   ├── admin/                                # Admin dashboard
│   │   │   ├── page.tsx                          # Admin home
│   │   │   ├── users/page.tsx                    # User management
│   │   │   └── analytics/page.tsx                # Analytics
│   │   │
│   │   ├── marketplace/                          # Public marketplace
│   │   │   ├── page.tsx                          # Marketplace home
│   │   │   └── rfq/page.tsx                      # RFQ listings
│   │   │
│   │   ├── seller/                               # Seller dashboard
│   │   │   ├── page.tsx                          # Seller home
│   │   │   ├── products/page.tsx                 # Product management
│   │   │   └── bids/page.tsx                     # Bid management
│   │   │
│   │   ├── escrow/                               # Escrow management
│   │   │   └── page.tsx                          # Escrow dashboard
│   │   │
│   │   ├── layout.tsx                            # Root layout
│   │   ├── page.tsx                              # Landing page
│   │   └── globals.css                           # Global styles
│   │
│   ├── components/                               # Reusable components
│   │   ├── ui/                                   # UI primitives
│   │   ├── forms/                                # Form components
│   │   ├── navigation/                           # Nav components
│   │   └── dashboard/                            # Dashboard widgets
│   │
│   ├── lib/                                      # Utilities
│   │   ├── api.ts                                # API client
│   │   ├── auth.ts                               # Auth utilities
│   │   └── utils.ts                              # Helper functions
│   │
│   └── middleware.ts                             # Next.js middleware (auth)
│
├── package.json                                  # NPM dependencies
├── tailwind.config.ts                            # Tailwind CSS config
├── tsconfig.json                                 # TypeScript config
└── next.config.ts                                # Next.js config
```

## Key Files by Security Function

### Authentication
- `security/JwtTokenProvider.java` - Token generation and validation
- `security/JwtAuthenticationFilter.java` - Request authentication
- `controller/SecureAuthController.java` - Login/register endpoints
- `frontend/middleware.ts` - Client-side route protection

### Authorization
- `security/ResourceAccessEvaluator.java` - SpEL authorization evaluator
- `service/OwnershipValidationService.java` - Ownership verification
- `entity/Role.java` - Role definitions
- `config/SecurityConfig.java` - URL pattern authorization

### Input Validation
- `security/InputSanitizationFilter.java` - XSS/SQLi prevention
- `dto/*.java` - Jakarta Validation constraints
- `controller/*Controller.java` - @Valid annotations

### Rate Limiting
- `security/RateLimitingFilter.java` - Global rate limiting
- `security/RateLimit.java` - Method-level annotation
- `security/RateLimitAspect.java` - Aspect enforcement

### Audit Logging
- `entity/AuditLog.java` - Audit log entity
- `service/AuditLogService.java` - Logging service
- `security/AuditAspect.java` - Automatic audit capture
- `repository/AuditLogRepository.java` - Audit queries

### File Security
- `service/SecureDocumentService.java` - Upload/download security
- `service/StorageService.java` - Storage abstraction
- `entity/Document.java` - File metadata

### Payment Security
- `controller/StripeController.java` - Webhook handling
- `service/StripeService.java` - Payment processing
- `service/EscrowService.java` - Escrow state machine
- `entity/EscrowPayment.java` - Payment state
```

## Environment Files

```
backend/.env.production.template     # Production secrets template
backend/.env                         # Local development (gitignored)
frontend/.env.local                  # Frontend environment (gitignored)
```

## Documentation

```
README.md                            # Main project documentation
SECURITY_MODEL.md                    # Security architecture
MVP_ARCHITECTURE.md                  # System architecture
GA_READINESS_ASSESSMENT.md           # Production readiness
SECURITY_REPORT.md                   # Security audit findings
```
