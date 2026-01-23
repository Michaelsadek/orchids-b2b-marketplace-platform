# Teleport Security Model

## Executive Summary

Teleport implements a **defense-in-depth** security architecture with multiple layers of protection. This document details how security is enforced at every level of the application stack.

---

## 1. Authentication Layer

### 1.1 Password Security

**Implementation**: `SecureAuthController.java`, `SecurityConfig.java`

```java
// Password hashing with BCrypt (cost factor 12)
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
}

// Password strength validation
private void validatePasswordStrength(String password) {
    if (password.length() < 8) throw new BadRequestException("...");
    if (!password.matches(".*[A-Z].*")) throw new BadRequestException("...");
    if (!password.matches(".*[a-z].*")) throw new BadRequestException("...");
    if (!password.matches(".*\\d.*")) throw new BadRequestException("...");
    if (!password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) throw new BadRequestException("...");
}
```

**Security Controls**:
- BCrypt with cost factor 12 (industry standard)
- Minimum 8 characters
- Requires: uppercase, lowercase, digit, special character
- No common password dictionary (can be added)

### 1.2 JWT Token Management

**Implementation**: `JwtTokenProvider.java`

```java
public TokenPair generateTokenPair(Authentication auth) {
    String accessToken = Jwts.builder()
        .setSubject(email)
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
        .signWith(getSigningKey(), SignatureAlgorithm.HS512)
        .compact();
        
    String refreshToken = Jwts.builder()
        .setId(UUID.randomUUID().toString())
        .setSubject(email)
        .claim("type", "REFRESH")
        .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpirationMs))
        .signWith(getSigningKey(), SignatureAlgorithm.HS512)
        .compact();
        
    return new TokenPair(accessToken, refreshToken);
}
```

**Token Lifecycle**:
| Token Type | Lifetime | Storage | Revocation |
|------------|----------|---------|------------|
| Access | 15 min | Client memory | Blacklist on logout |
| Refresh | 7 days | HttpOnly cookie | Rotation + blacklist |

### 1.3 Token Blacklisting

**Implementation**: `JwtTokenProvider.java`

```java
private final Set<String> tokenBlacklist = ConcurrentHashMap.newKeySet();

public void revokeToken(String token) {
    if (token != null && !token.isEmpty()) {
        tokenBlacklist.add(token);
    }
}

public boolean isTokenBlacklisted(String token) {
    return tokenBlacklist.contains(token);
}
```

---

## 2. Authorization Layer

### 2.1 Role-Based Access Control (RBAC)

**Implementation**: `Role.java`, `SecurityConfig.java`

```java
public enum Role {
    ADMIN,      // Full platform access
    BUYER,      // Create RFQs, manage payments
    SELLER,     // Respond to RFQs, manage products
    SUPPORT,    // Read-only compliance access
    IMPORTER,   // Alias for BUYER
    EXPORTER,   // Alias for SELLER
    SHIPPING,   // Logistics partner
    GUEST       // Limited access
}
```

**Controller Protection**:
```java
@PreAuthorize("hasAnyRole('BUYER', 'IMPORTER', 'ADMIN')")
public ResponseEntity<ApiResponse<RFQResponse>> createRFQ(...) {
    // Only buyers can create RFQs
}

@PreAuthorize("hasAnyRole('SELLER', 'EXPORTER', 'ADMIN')")
public ResponseEntity<ApiResponse<BidDTO>> createBid(...) {
    // Only sellers can submit bids
}

@PreAuthorize("hasAnyRole('SUPPORT', 'ADMIN')")
public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getAuditLogs(...) {
    // Only support/admin can view audit logs
}
```

### 2.2 Ownership Validation (IDOR Prevention)

**Implementation**: `OwnershipValidationService.java`, `ResourceAccessEvaluator.java`

This is the **CRITICAL** security layer that prevents Insecure Direct Object Reference attacks.

```java
@Component("resourceAccessEvaluator")
public class ResourceAccessEvaluator {
    
    private final OwnershipValidationService ownershipValidationService;
    
    public boolean canAccessRFQ(Authentication auth, Long rfqId) {
        if (!auth.isAuthenticated()) return false;
        if (isAdmin(auth)) return true;
        
        Long userId = getUserId(auth);
        return ownershipValidationService.canAccessRFQ(userId, rfqId);
    }
}

// In OwnershipValidationService:
@Transactional(readOnly = true)
public boolean canAccessRFQ(Long userId, Long rfqId) {
    Optional<RFQ> rfq = rfqRepository.findById(rfqId);
    if (rfq.isEmpty()) return false;
    
    RFQ r = rfq.get();
    boolean isOwner = r.getCreatedBy() != null && r.getCreatedBy().getId().equals(userId);
    boolean isImporter = r.getImporter() != null && r.getImporter().getId().equals(userId);
    boolean isTargeted = r.getTargetExporters() != null &&
            r.getTargetExporters().stream().anyMatch(u -> u.getId().equals(userId));
    
    boolean canAccess = isOwner || isImporter || isTargeted || r.getStatus() == RFQ.RfqStatus.OPEN;
    
    if (!canAccess) logViolation(userId, "RFQ", rfqId);
    return canAccess;
}
```

**Protected Resources**:
| Resource | Ownership Check Method |
|----------|------------------------|
| RFQ | `canAccessRFQ()` - Creator, Importer, or Targeted Exporter |
| Bid | `canAccessBid()` - Bidder or RFQ Owner |
| Shipment | `canAccessShipment()` - Importer, Exporter, or Shipping Company |
| Document | `canAccessDocument()` - Owner or Shared recipients |
| Escrow | `canAccessEscrow()` - Payer or Payee |
| Dispute | `canAccessDispute()` - Escrow parties |

### 2.3 Controller Security Pattern

Every controller endpoint follows this pattern:

```java
@GetMapping("/{id}")
@PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessRFQ(authentication, #id)")
@RateLimit(limit = 10, windowSeconds = 60)
public ResponseEntity<ApiResponse<RFQResponse>> getRFQById(
        @PathVariable @Min(1) Long id,
        @AuthenticationPrincipal User user) {
    
    // If we reach here, all security checks have passed:
    // 1. User is authenticated (JWT valid)
    // 2. User has permission to access this specific RFQ
    // 3. Request is within rate limits
    // 4. Input is validated (@Min(1) ensures positive ID)
    
    return ResponseEntity.ok(ApiResponse.success(rfqService.getRFQById(id, user)));
}
```

---

## 3. Input Validation Layer

### 3.1 DTO Validation

**Implementation**: All `*DTO.java` files use Jakarta Validation

```java
public static class CreateRequest {
    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 200, message = "Title must be 5-200 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(max = 5000)
    private String description;
    
    @NotNull
    @Min(1)
    private Integer quantity;
    
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be 3 uppercase letters")
    private String currency;
    
    @Future(message = "Closing date must be in the future")
    private LocalDate closingDate;
}
```

### 3.2 Input Sanitization Filter

**Implementation**: `InputSanitizationFilter.java`

Runs **BEFORE** any controller processing:

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class InputSanitizationFilter extends OncePerRequestFilter {
    
    // SQL Injection patterns
    private static final List<Pattern> SQL_INJECTION_PATTERNS = Arrays.asList(
        Pattern.compile("(?i)('\\s*(OR|AND)\\s+')"),
        Pattern.compile("(?i)(\\bUNION\\b.*\\bSELECT\\b)"),
        // ... more patterns
    );
    
    // XSS patterns
    private static final List<Pattern> XSS_PATTERNS = Arrays.asList(
        Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE),
        // ... more patterns
    );
    
    // Path traversal patterns
    private static final List<Pattern> PATH_TRAVERSAL_PATTERNS = Arrays.asList(
        Pattern.compile("\\.\\./"),
        Pattern.compile("%2e%2e[%/\\\\]", Pattern.CASE_INSENSITIVE),
        // ... more patterns
    );
}
```

---

## 4. Rate Limiting Layer

### 4.1 Global Rate Limiting

**Implementation**: `RateLimitingFilter.java`

```java
@Component
public class RateLimitingFilter extends OncePerRequestFilter {
    
    @Value("${security.rate-limit.requests-per-minute:60}")
    private int requestsPerMinute;
    
    @Value("${security.rate-limit.login-attempts-per-minute:5}")
    private int loginAttemptsPerMinute;
    
    // Stricter limits for auth endpoints
    private boolean isAuthEndpoint(String path) {
        return path.startsWith("/api/auth/login") ||
               path.startsWith("/api/auth/register");
    }
}
```

### 4.2 Method-Level Rate Limiting

**Implementation**: `@RateLimit` annotation + `RateLimitAspect.java`

```java
@PostMapping
@RateLimit(limit = 5, windowSeconds = 3600) // 5 per hour
public ResponseEntity<ApiResponse<RFQResponse>> createRFQ(...) {
    // Rate-limited endpoint
}

@PostMapping("/login")
@RateLimit(limit = 5, windowSeconds = 300) // 5 per 5 minutes
public ResponseEntity<?> login(...) {
    // Strict rate limiting for login
}
```

### 4.3 Account Lockout

**Implementation**: `SecureAuthController.java`, `AuditLogService.java`

```java
// Check for excessive failed logins
if (auditLogService.hasExcessiveFailedLogins(request.getEmail(), 5, 15)) {
    auditLogService.logBruteForceAttempt(request.getEmail(), clientIP);
    throw new BadRequestException("Account temporarily locked due to multiple failed login attempts.");
}
```

---

## 5. Audit Logging Layer

### 5.1 Audit Log Structure

**Implementation**: `AuditLog.java`, `AuditLogService.java`

```java
@Entity
@Table(name = "audit_logs")
public class AuditLog {
    private Long id;
    private User user;
    private String actionType;      // e.g., "LOGIN_SUCCESS", "RFQ_CREATED"
    private String entityType;      // e.g., "RFQ", "User"
    private Long entityId;          // ID of affected resource
    private String description;     // Human-readable description
    private String ipAddress;       // Client IP
    private String userAgent;       // Browser/client info
    private LocalDateTime timestamp;// When it happened
}
```

### 5.2 Logged Actions

| Action Type | Trigger | Severity |
|-------------|---------|----------|
| `LOGIN_SUCCESS` | Successful login | INFO |
| `LOGIN_FAILURE` | Failed login attempt | WARN |
| `BRUTE_FORCE_ATTEMPT` | 5+ failed logins | CRITICAL |
| `UNAUTHORIZED_ACCESS_ATTEMPT` | IDOR attempt blocked | CRITICAL |
| `RFQ_CREATED` | New RFQ created | INFO |
| `BID_SUBMITTED` | Bid placed | INFO |
| `PAYMENT_INITIATED` | Escrow funded | INFO |
| `DOCUMENT_UPLOADED` | File upload | INFO |
| `DOCUMENT_ACCESS_DENIED` | Unauthorized file access | WARN |
| `PASSWORD_CHANGE` | User changed password | INFO |

### 5.3 Violation Logging

```java
private void logViolation(Long userId, String resourceType, Long resourceId) {
    AuditLog logEntry = AuditLog.builder()
            .user(user)
            .actionType("UNAUTHORIZED_ACCESS_ATTEMPT")
            .entityType(resourceType)
            .entityId(resourceId)
            .description("User tried to access " + resourceType + " without permission")
            .build();
    auditLogRepository.save(logEntry);
    log.warn("SECURITY VIOLATION: User {} attempted to access {} #{}", userId, resourceType, resourceId);
}
```

---

## 6. File Upload Security

### 6.1 File Validation

**Implementation**: `SecureDocumentService.java`

```java
// Allowed file types
private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
    "pdf", "doc", "docx", "xls", "xlsx", "jpg", "jpeg", "png", "gif", "txt", "csv"
);

private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
    "application/pdf",
    "application/msword",
    "image/jpeg",
    "image/png",
    // ... more types
);

// Malicious file signatures (magic bytes)
private static final Map<String, byte[]> DANGEROUS_SIGNATURES = Map.of(
    "exe", new byte[] { 0x4D, 0x5A },           // Windows executable
    "elf", new byte[] { 0x7F, 0x45, 0x4C, 0x46 } // Linux executable
);
```

### 6.2 Signed Download URLs

```java
public String generateSignedDownloadUrl(Long documentId, User requestingUser) {
    // Verify access first
    getDocument(documentId, requestingUser);
    
    long expiryTime = Instant.now().plusSeconds(signedUrlExpiryMinutes * 60L).toEpochMilli();
    String dataToSign = documentId + ":" + expiryTime + ":" + requestingUser.getId();
    String signature = generateSignature(dataToSign); // HMAC-SHA256
    
    return String.format("/api/documents/download/%d?expires=%d&userId=%d&signature=%s",
            documentId, expiryTime, requestingUser.getId(), signature);
}
```

---

## 7. Payment Security

### 7.1 Stripe Integration

**Implementation**: `StripeController.java`, `StripeService.java`

**Security Principles**:
1. **No raw card data**: All card handling by Stripe.js
2. **Webhook signature verification**: All webhooks cryptographically verified
3. **Escrow model**: Funds held until milestones met
4. **Audit logging**: All payment events logged

```java
@PostMapping("/webhook")
public ResponseEntity<String> handleWebhook(
        @RequestBody String payload,
        @RequestHeader("Stripe-Signature") String sigHeader) {
    
    Event event;
    try {
        event = Webhook.constructEvent(payload, sigHeader, stripeConfig.getWebhookSecret());
    } catch (SignatureVerificationException e) {
        log.error("Webhook signature verification failed: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
    }
    
    // Process verified webhook...
}
```

---

## 8. Request Flow Security

### Complete Request Lifecycle

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           INCOMING REQUEST                              │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 1. RateLimitingFilter                                                   │
│    - Check if IP is blocked                                             │
│    - Increment request counter                                          │
│    - Return 429 if limit exceeded                                       │
└─────────────────────────────────────────────────────────────────────────┘
                                    │ PASS
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 2. InputSanitizationFilter                                              │
│    - Check URL for path traversal                                       │
│    - Check query params for SQL/XSS                                     │
│    - Check headers for attack patterns                                  │
│    - Return 400 if malicious                                            │
└─────────────────────────────────────────────────────────────────────────┘
                                    │ PASS
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 3. JwtAuthenticationFilter                                              │
│    - Extract JWT from Authorization header                              │
│    - Validate signature and expiration                                  │
│    - Check if token is blacklisted                                      │
│    - Set SecurityContext                                                │
│    - Return 401 if invalid                                              │
└─────────────────────────────────────────────────────────────────────────┘
                                    │ PASS
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 4. SecurityFilterChain                                                  │
│    - Spring Security authorization check                                │
│    - Match URL patterns to required auth                                │
│    - Return 403 if not authorized                                       │
└─────────────────────────────────────────────────────────────────────────┘
                                    │ PASS
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 5. @PreAuthorize (Method Security)                                      │
│    - Check role requirements                                            │
│    - Invoke ResourceAccessEvaluator for ownership                       │
│    - Return 403 if not authorized                                       │
└─────────────────────────────────────────────────────────────────────────┘
                                    │ PASS
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 6. @Valid (Input Validation)                                            │
│    - Validate DTO constraints                                           │
│    - Return 400 if validation fails                                     │
└─────────────────────────────────────────────────────────────────────────┘
                                    │ PASS
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 7. Controller Method                                                    │
│    - Execute business logic                                             │
│    - Service layer additional checks                                    │
│    - Audit logging                                                      │
│    - Return response                                                    │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 9. Security Checklist

### ✅ Implemented

- [x] BCrypt password hashing (cost 12)
- [x] Password strength policy
- [x] JWT access tokens (15 min)
- [x] Refresh token rotation (7 days)
- [x] Token blacklisting on logout
- [x] Role-based access control (RBAC)
- [x] Ownership validation (IDOR prevention)
- [x] Rate limiting (per IP and per user)
- [x] Account lockout after failed logins
- [x] Input validation (DTO constraints)
- [x] SQL injection prevention (prepared statements)
- [x] XSS prevention (input sanitization)
- [x] Path traversal prevention
- [x] Command injection prevention
- [x] Secure file upload validation
- [x] Magic byte checking for executables
- [x] Signed download URLs
- [x] Webhook signature verification
- [x] Comprehensive audit logging
- [x] CORS configuration
- [x] Secure headers

### ⚠️ Recommended for Production

- [ ] Web Application Firewall (WAF)
- [ ] DDoS protection (Cloudflare/AWS Shield)
- [ ] CAPTCHA on registration
- [ ] Multi-factor authentication (MFA)
- [ ] IP geolocation blocking
- [ ] Real-time virus scanning (ClamAV)
- [ ] SIEM integration
- [ ] Penetration testing

---

## 10. Incident Response

### Security Event Handling

1. **Detection**: Audit logs + log aggregation
2. **Alerting**: Critical events trigger notifications
3. **Investigation**: Support role can query audit logs
4. **Remediation**: Admin can lock accounts, revoke tokens
5. **Post-Mortem**: Full audit trail available

### Emergency Procedures

| Scenario | Action |
|----------|--------|
| Brute force detected | Automatic IP block (15 min) |
| Token compromise suspected | Revoke all user tokens |
| Data breach | GDPR data export + notification |
| System compromise | Kill switch (feature flags) |

---

*Document Version: 1.0*  
*Last Updated: January 2026*
