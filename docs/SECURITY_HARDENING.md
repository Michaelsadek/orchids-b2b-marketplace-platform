# Security Hardening Implementation

## Overview

This document describes the security hardening measures implemented in the Teleport B2B Marketplace platform. All implementations follow OWASP ASVS L2 requirements and industry best practices.

---

## 1. Rate Limiting (OWASP A05:2021 - Security Misconfiguration)

### Implementation: `EnhancedRateLimitingFilter.java`

#### Features
- **IP-based limiting** for anonymous requests
- **User-based limiting** for authenticated requests
- **Endpoint-specific limits** with stricter rates for sensitive operations
- **Sliding window algorithm** for accurate rate calculation
- **Graceful 429 responses** with `Retry-After` header
- **Automatic temporary blocking** after repeated violations

#### Rate Limits

| Endpoint Type | Limit | Window | Description |
|--------------|-------|--------|-------------|
| General API | 60 req | 1 min | Standard API requests |
| Authenticated User | 120 req | 1 min | Higher limit for authenticated users |
| Login | 5 attempts | 1 min | Prevents brute-force attacks |
| Registration | 3 attempts | 1 min | Prevents spam registrations |
| Password Reset | 3 attempts | 1 hour | Prevents enumeration |
| MFA Verification | 3 attempts | 1 min | Prevents MFA bypass attempts |
| File Upload | 10 uploads | 1 min | Prevents resource exhaustion |
| Admin Operations | 30 ops | 1 min | Limits sensitive admin actions |

#### Configuration

```properties
# Enable/disable globally
security.rate-limit.enabled=true

# Adjust limits via environment variables
RATE_LIMIT_GENERAL=60
RATE_LIMIT_LOGIN=5
RATE_LIMIT_REGISTER=3
RATE_LIMIT_BLOCK_MINUTES=15
```

#### Response Format

```json
{
  "status": 429,
  "error": "Too Many Requests",
  "message": "Too many login attempts. Please wait before trying again.",
  "retryAfter": 45,
  "timestamp": 1705849200000
}
```

#### Headers

```
X-RateLimit-Limit: 60
X-RateLimit-Remaining: 45
X-RateLimit-Reset: 1705849260
Retry-After: 45
```

---

## 2. Input Validation & Sanitization (OWASP A03:2021 - Injection)

### Implementation: `InputValidationService.java`

#### Features
- **Schema-based validation** with field definitions
- **Type checking** (string, email, phone, UUID, etc.)
- **Length limits** (min/max for strings and arrays)
- **Range validation** for numbers
- **Pattern matching** with safe regex patterns
- **Rejection of unexpected fields** (deny unknown)
- **XSS/SQL injection detection**
- **Path traversal prevention**
- **Unicode normalization**

#### Validation Types

| Type | Validation | Example |
|------|------------|---------|
| `EMAIL` | RFC 5321 format | `user@example.com` |
| `PASSWORD` | 8+ chars, complexity | `Secure@123` |
| `UUID` | RFC 4122 format | `550e8400-e29b-41d4-a716-446655440000` |
| `PHONE` | E.164 format | `+1234567890` |
| `URL` | HTTP/HTTPS only | `https://example.com` |
| `ISO_COUNTRY` | 2-3 letter code | `US`, `USA` |
| `ISO_CURRENCY` | 3 letter code | `USD`, `EUR` |

#### Injection Detection

The service detects and blocks:
- SQL injection patterns (`'`, `--`, `UNION`, `SELECT`, etc.)
- XSS patterns (`<script>`, `javascript:`, `onerror=`, etc.)
- Path traversal (`../`, `..\\`, `%2e%2e`)

#### Usage Example

```java
// Define schema
Map<String, FieldDefinition> schema = Map.of(
    "email", FieldDefinition.email().required(),
    "password", FieldDefinition.password().required(),
    "name", FieldDefinition.string().required().minLength(2).maxLength(100)
);

// Validate input
ValidationResult result = validationService.validateAndSanitize(input, schema, true);

if (!result.valid) {
    return ResponseEntity.badRequest().body(Map.of(
        "errors", result.errors
    ));
}

// Use sanitized data
String email = result.sanitizedData.get("email").asText();
```

---

## 3. Secure API Key Handling (OWASP A02:2021 - Cryptographic Failures)

### Implementation: `SecureApiKeyConfig.java`

#### Features
- **Environment variable loading** (no hard-coded keys)
- **Startup validation** to catch misconfigurations
- **Placeholder detection** (rejects common weak values)
- **Entropy checking** (rejects low-entropy keys)
- **Production enforcement** (fails startup with weak keys)
- **Key generation utilities** for rotation

#### Key Requirements

| Key | Min Length | Required | Notes |
|-----|------------|----------|-------|
| `JWT_SECRET` | 32 chars | Yes | Base64 encoded |
| `ENCRYPTION_SECRET_KEY` | 32 chars | Yes | AES-256 key |
| `ENCRYPTION_SALT` | 16 chars | Yes | For key derivation |
| `STRIPE_SECRET_KEY` | - | No | Must start with `sk_` |
| `STRIPE_WEBHOOK_SECRET` | 20 chars | No | From Stripe dashboard |

#### Validation Rules

1. **Placeholder Detection**: Rejects values containing:
   - `placeholder`, `default`, `changeme`, `secret`, `example`, `test`
   - Repeating characters like `xxx`, `000`

2. **Entropy Check**: Requires at least 2 character classes:
   - Uppercase letters
   - Lowercase letters
   - Numbers
   - Special characters

3. **Production Mode**: Application fails to start if:
   - Required keys are missing
   - Test Stripe keys are used (`sk_test_*`)
   - Keys fail validation

#### Key Generation

```bash
# Generate secure keys
openssl rand -base64 32  # For 256-bit keys
openssl rand -base64 16  # For 128-bit keys

# Or use Java
SecureApiKeyConfig.generateSecureKey(32);
```

---

## 4. Security Headers

### Configured in `application.properties`

```properties
# Session cookies
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.secure=true  # In production
server.servlet.session.cookie.same-site=Lax
```

### Recommended Nginx/Apache Headers

```nginx
# Add these in your reverse proxy
add_header X-Frame-Options "SAMEORIGIN" always;
add_header X-Content-Type-Options "nosniff" always;
add_header X-XSS-Protection "1; mode=block" always;
add_header Referrer-Policy "strict-origin-when-cross-origin" always;
add_header Content-Security-Policy "default-src 'self'; script-src 'self' 'unsafe-inline' 'unsafe-eval' https://js.stripe.com; style-src 'self' 'unsafe-inline'; img-src 'self' data: https:; connect-src 'self' https://api.stripe.com; frame-src https://js.stripe.com https://hooks.stripe.com;" always;
```

---

## 5. Secure Authentication

### Implementation: `SecureAuthController.java`

#### Features
- **Schema-validated inputs**
- **Constant-time email enumeration protection**
- **Role restriction for self-registration**
- **Audit logging of all auth events**
- **Generic error messages** (prevents information leakage)

#### Allowed Self-Registration Roles
- `BUYER`
- `SELLER`

#### Restricted Roles (Admin-created only)
- `ADMIN`
- `SUPPORT`

---

## 6. Deployment Checklist

### Before Production

- [ ] Set `spring.profiles.active=prod`
- [ ] Generate all cryptographic keys with `openssl rand -base64 32`
- [ ] Configure Stripe live keys (`sk_live_*`)
- [ ] Enable `SECURE_COOKIES=true`
- [ ] Configure HTTPS/TLS
- [ ] Set up WAF with OWASP rules
- [ ] Enable rate limiting (`RATE_LIMIT_ENABLED=true`)
- [ ] Configure log aggregation
- [ ] Set up security monitoring/alerting
- [ ] Review CORS origins
- [ ] Enable audit logging
- [ ] Test with OWASP ZAP or similar

### Environment Variables Required

```bash
# Critical secrets (MUST change)
export JWT_SECRET=$(openssl rand -base64 32)
export ENCRYPTION_SECRET_KEY=$(openssl rand -base64 32)
export ENCRYPTION_SALT=$(openssl rand -base64 16)
export STRIPE_SECRET_KEY=sk_live_your_key
export STRIPE_WEBHOOK_SECRET=whsec_your_secret

# Database
export DB_PASSWORD=your_secure_password

# Features
export RATE_LIMIT_ENABLED=true
export SECURE_COOKIES=true
export SPRING_PROFILES_ACTIVE=prod
```

---

## 7. Security Monitoring

### Key Metrics to Monitor

1. **Rate Limit Violations**
   - Log: `SECURITY: Rate limit exceeded`
   - Alert threshold: >100/hour from single IP

2. **Failed Login Attempts**
   - Log: `SECURITY: Failed login attempt`
   - Alert threshold: >10/hour for single account

3. **Injection Attempts**
   - Log: `SECURITY: Potential injection attempt`
   - Alert threshold: Any occurrence

4. **API Key Validation Failures**
   - Log: `SECURITY: Invalid API key`
   - Alert threshold: Any occurrence in production

---

## 8. File Structure

```
src/main/java/com/teleport/marketplace/
├── config/
│   └── SecureApiKeyConfig.java       # API key validation
├── security/
│   ├── EnhancedRateLimitingFilter.java  # Rate limiting
│   ├── InputValidationService.java      # Input validation
│   └── RequestValidationAspect.java     # AOP validation
└── controller/
    └── SecureAuthController.java        # Secure auth endpoints
```

---

## References

- [OWASP ASVS v4.0](https://owasp.org/www-project-application-security-verification-standard/)
- [OWASP Top 10 2021](https://owasp.org/Top10/)
- [NIST SP 800-63B](https://pages.nist.gov/800-63-3/sp800-63b.html)
- [CWE/SANS Top 25](https://cwe.mitre.org/top25/)
