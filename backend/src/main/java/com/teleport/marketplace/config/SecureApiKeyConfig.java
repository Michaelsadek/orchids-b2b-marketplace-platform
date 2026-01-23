package com.teleport.marketplace.config;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import jakarta.annotation.PostConstruct;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

/**
 * Secure API Key Configuration - OWASP ASVS L2 Compliant
 * 
 * This configuration class ensures all API keys are:
 * - Loaded from environment variables (never hard-coded)
 * - Validated at startup to prevent misconfiguration
 * - Not logged or exposed in error messages
 * - Checked for minimum security requirements
 * 
 * Security Requirements:
 * 1. All keys MUST come from environment variables
 * 2. Default placeholder values trigger startup warnings
 * 3. Production mode requires valid keys
 * 4. Keys are validated for minimum entropy/length
 * 
 * Usage:
 * - Set environment variables before starting the application
 * - Use Docker secrets or Kubernetes secrets in production
 * - Rotate keys regularly using the key rotation mechanism
 */
@Configuration
@Slf4j
@Getter
public class SecureApiKeyConfig {

    private final Environment environment;

    // ============================================================
    // JWT CONFIGURATION
    // ============================================================

    @Value("${jwt.secret:#{null}}")
    private String jwtSecret;

    @Value("${teleport.jwt.secret:#{null}}")
    private String teleportJwtSecret;

    @Value("${jwt.expiration:900000}")
    private long jwtExpiration;

    @Value("${jwt.refresh-expiration:604800000}")
    private long jwtRefreshExpiration;

    // ============================================================
    // STRIPE CONFIGURATION
    // ============================================================

    @Value("${stripe.api.key:#{null}}")
    private String stripeApiKey;

    @Value("${stripe.secret.key:#{null}}")
    private String stripeSecretKey;

    @Value("${stripe.webhook.secret:#{null}}")
    private String stripeWebhookSecret;

    // ============================================================
    // ENCRYPTION CONFIGURATION
    // ============================================================

    @Value("${encryption.secret-key:#{null}}")
    private String encryptionSecretKey;

    @Value("${encryption.salt:#{null}}")
    private String encryptionSalt;

    // ============================================================
    // DOCUMENT SIGNING
    // ============================================================

    @Value("${document.signing-key:#{null}}")
    private String documentSigningKey;

    // ============================================================
    // ENVIRONMENT
    // ============================================================

    @Value("${spring.profiles.active:prod}")
    private String activeProfile;

    private boolean isProduction;

    public SecureApiKeyConfig(Environment environment) {
        this.environment = environment;
    }

    // ============================================================
    // VALIDATION ON STARTUP
    // ============================================================

    @PostConstruct
    public void validateConfiguration() {
        log.info("========================================");
        log.info("API KEY SECURITY VALIDATION");
        log.info("========================================");

        isProduction = "prod".equals(activeProfile) || "production".equals(activeProfile);

        // Track validation status
        boolean allValid = true;

        // Validate JWT secrets
        allValid &= validateKey("JWT_SECRET", jwtSecret, 32, true);
        allValid &= validateKey("TELEPORT_JWT_SECRET", teleportJwtSecret, 32, false);

        // Validate Stripe keys
        allValid &= validateStripeKey("STRIPE_SECRET_KEY", stripeApiKey);
        allValid &= validateStripeKey("STRIPE_SECRET_KEY", stripeSecretKey);
        allValid &= validateKey("STRIPE_WEBHOOK_SECRET", stripeWebhookSecret, 20, false);

        // Validate encryption keys
        allValid &= validateKey("ENCRYPTION_SECRET_KEY", encryptionSecretKey, 32, true);
        allValid &= validateKey("ENCRYPTION_SALT", encryptionSalt, 16, true);

        // Validate document signing key
        allValid &= validateKey("DOCUMENT_SIGNING_KEY", documentSigningKey, 32, false);

        if (!allValid) {
            if (isProduction) {
                log.error("========================================");
                log.error("CRITICAL: Invalid API key configuration in production!");
                log.error("Application will not start with missing or weak keys.");
                log.error("========================================");
                throw new SecurityException(
                        "Invalid API key configuration. Check logs for details. " +
                                "All keys must be properly configured in production.");
            } else {
                log.warn("========================================");
                log.warn("WARNING: Running with insecure API key configuration");
                log.warn("This is ONLY acceptable in development mode");
                log.warn("========================================");
            }
        } else {
            log.info("========================================");
            log.info("All API keys validated successfully");
            log.info("========================================");
        }
    }

    private boolean validateKey(String keyName, String keyValue, int minLength, boolean required) {
        // Check if key exists
        if (keyValue == null || keyValue.isEmpty()) {
            if (required) {
                log.error("❌ {} is not configured (required)", keyName);
                return false;
            } else {
                log.warn("⚠️ {} is not configured (optional)", keyName);
                return true;
            }
        }

        // Check for placeholder values
        if (isPlaceholderValue(keyValue)) {
            log.warn("⚠️ {} appears to be using a placeholder value", keyName);
            return !isProduction;
        }

        // Check minimum length
        if (keyValue.length() < minLength) {
            log.warn("⚠️ {} is shorter than recommended ({} chars, minimum: {})",
                    keyName, keyValue.length(), minLength);
            return !isProduction;
        }

        // Check for low entropy (common weak keys)
        if (hasLowEntropy(keyValue)) {
            log.warn("⚠️ {} appears to have low entropy (weak key)", keyName);
            return !isProduction;
        }

        log.info("✓ {} is properly configured", keyName);
        return true;
    }

    private boolean validateStripeKey(String keyName, String keyValue) {
        if (keyValue == null || keyValue.isEmpty()) {
            log.warn("⚠️ {} is not configured", keyName);
            return !isProduction;
        }

        // Stripe secret keys should start with sk_live_ or sk_test_
        if (!keyValue.startsWith("sk_")) {
            log.warn("⚠️ {} does not appear to be a valid Stripe secret key", keyName);
            return !isProduction;
        }

        // Check if using test key in production
        if (isProduction && keyValue.startsWith("sk_test_")) {
            log.error("❌ {} is using a TEST key in production!", keyName);
            return false;
        }

        // Check for placeholder
        if (keyValue.contains("placeholder")) {
            log.warn("⚠️ {} appears to be using a placeholder value", keyName);
            return !isProduction;
        }

        log.info("✓ {} is properly configured", keyName);
        return true;
    }

    private boolean isPlaceholderValue(String value) {
        if (value == null)
            return true;
        String lower = value.toLowerCase();
        return lower.contains("placeholder") ||
                lower.contains("default") ||
                lower.contains("changeme") ||
                lower.contains("secret") ||
                lower.contains("example") ||
                lower.equals("xxx") ||
                lower.equals("yyy") ||
                lower.equals("zzz") ||
                lower.equals("test") ||
                lower.matches("^x+$") ||
                lower.matches("^0+$");
    }

    private boolean hasLowEntropy(String value) {
        if (value == null || value.length() < 8)
            return true;

        // Check for repeating patterns
        if (value.matches("^(.)\\1+$"))
            return true; // All same character
        if (value.matches("^(..)\\1+$"))
            return true; // Repeating 2-char pattern
        if (value.matches("^(...)\\1+$"))
            return true; // Repeating 3-char pattern

        // Check character class diversity
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : value.toCharArray()) {
            if (Character.isUpperCase(c))
                hasUpper = true;
            else if (Character.isLowerCase(c))
                hasLower = true;
            else if (Character.isDigit(c))
                hasDigit = true;
            else
                hasSpecial = true;
        }

        int classCount = (hasUpper ? 1 : 0) + (hasLower ? 1 : 0) + (hasDigit ? 1 : 0) + (hasSpecial ? 1 : 0);
        return classCount < 2; // Need at least 2 character classes
    }

    // ============================================================
    // SECURE KEY GENERATION (for development/rotation)
    // ============================================================

    /**
     * Generate a cryptographically secure random key.
     * Use this to generate new keys for rotation.
     */
    public static String generateSecureKey(int byteLength) {
        byte[] bytes = new byte[byteLength];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Log key generation instructions for setup.
     */
    public void logKeyGenerationInstructions() {
        log.info("========================================");
        log.info("SECURE KEY GENERATION INSTRUCTIONS");
        log.info("========================================");
        log.info("Generate new secure keys using these commands:");
        log.info("");
        log.info("For JWT_SECRET (256-bit):");
        log.info("  export JWT_SECRET=$(openssl rand -base64 32)");
        log.info("");
        log.info("For ENCRYPTION_SECRET_KEY (256-bit):");
        log.info("  export ENCRYPTION_SECRET_KEY=$(openssl rand -base64 32)");
        log.info("");
        log.info("For ENCRYPTION_SALT (128-bit):");
        log.info("  export ENCRYPTION_SALT=$(openssl rand -base64 16)");
        log.info("");
        log.info("For DOCUMENT_SIGNING_KEY (256-bit):");
        log.info("  export DOCUMENT_SIGNING_KEY=$(openssl rand -base64 32)");
        log.info("");
        log.info("Or use the Java method:");
        log.info("  SecureApiKeyConfig.generateSecureKey(32) // for 256-bit keys");
        log.info("  SecureApiKeyConfig.generateSecureKey(16) // for 128-bit keys");
        log.info("========================================");
    }

    // ============================================================
    // KEY ROTATION SUPPORT
    // ============================================================

    /**
     * Check if a key rotation is needed based on age.
     * In a real system, you'd track key creation dates.
     */
    public boolean isKeyRotationRecommended() {
        // This is a placeholder - in production, track key ages
        // and recommend rotation every 90 days
        return false;
    }

    /**
     * Get the effective JWT secret (handles fallback).
     */
    public String getEffectiveJwtSecret() {
        // Prefer teleport-specific secret, fall back to generic
        return teleportJwtSecret != null && !teleportJwtSecret.isEmpty()
                ? teleportJwtSecret
                : jwtSecret;
    }

    /**
     * Get the effective Stripe secret key.
     */
    public String getEffectiveStripeSecretKey() {
        // Both should be the same, but handle inconsistency
        return stripeSecretKey != null && !stripeSecretKey.isEmpty()
                ? stripeSecretKey
                : stripeApiKey;
    }
}
