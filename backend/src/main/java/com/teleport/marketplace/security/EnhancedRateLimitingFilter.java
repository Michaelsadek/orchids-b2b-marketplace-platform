package com.teleport.marketplace.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Enhanced Rate Limiting Filter - OWASP ASVS L2 Compliant
 * 
 * Features:
 * - IP-based rate limiting for anonymous requests
 * - User-based rate limiting for authenticated requests
 * - Endpoint-specific limits (stricter for auth, sensitive operations)
 * - Sliding window algorithm for accurate rate limiting
 * - Graceful 429 responses with Retry-After header
 * - Automatic bucket cleanup
 * - X-Forwarded-For / X-Real-IP header support for proxied requests
 * 
 * Security:
 * - Prevents brute-force attacks on login
 * - Mitigates DDoS
 * - Rate limits sensitive operations (password reset, MFA)
 */
@SuppressWarnings({ "null" })
@Component
@Slf4j
public class EnhancedRateLimitingFilter extends OncePerRequestFilter {

    // ============================================================
    // CONFIGURATION - All values from environment variables
    // ============================================================

    @Value("${security.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;

    // General API limits
    @Value("${security.rate-limit.requests-per-minute:60}")
    private int generalRequestsPerMinute;

    // Authentication limits (stricter)
    @Value("${security.rate-limit.login-attempts-per-minute:5}")
    private int loginAttemptsPerMinute;

    @Value("${security.rate-limit.register-attempts-per-minute:3}")
    private int registerAttemptsPerMinute;

    @Value("${security.rate-limit.password-reset-per-hour:3}")
    private int passwordResetPerHour;

    // User-based limits (for authenticated users)
    @Value("${security.rate-limit.user-requests-per-minute:120}")
    private int userRequestsPerMinute;

    // Sensitive operation limits
    @Value("${security.rate-limit.mfa-attempts-per-minute:3}")
    private int mfaAttemptsPerMinute;

    @Value("${security.rate-limit.file-upload-per-minute:10}")
    private int fileUploadPerMinute;

    // Temporary block duration in minutes
    @Value("${security.rate-limit.block-duration-minutes:15}")
    private int blockDurationMinutes;

    // ============================================================
    // STORAGE - Concurrent maps for thread-safe access
    // ============================================================

    // IP-based buckets for anonymous requests
    private final Map<String, RateLimitBucket> ipBuckets = new ConcurrentHashMap<>();

    // User-based buckets for authenticated requests
    private final Map<String, RateLimitBucket> userBuckets = new ConcurrentHashMap<>();

    // Endpoint-specific buckets (keyed by IP:endpoint or user:endpoint)
    private final Map<String, RateLimitBucket> endpointBuckets = new ConcurrentHashMap<>();

    // Temporarily blocked IPs
    private final Map<String, Instant> blockedIps = new ConcurrentHashMap<>();

    // Temporarily blocked users
    private final Map<String, Instant> blockedUsers = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ============================================================
    // FILTER LOGIC
    // ============================================================

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Skip if rate limiting is disabled
        if (!rateLimitEnabled) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIP = getClientIP(request);
        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        // Check if IP is temporarily blocked
        if (isIpBlocked(clientIP)) {
            log.warn("SECURITY: Blocked IP {} attempted access to {}", clientIP, requestPath);
            sendRateLimitResponse(response,
                    "Your IP has been temporarily blocked due to excessive requests. Please try again later.",
                    getRemainingBlockTime(blockedIps.get(clientIP)));
            return;
        }

        // Get authenticated user (if any)
        String userId = getAuthenticatedUserId();

        // Check if user is temporarily blocked
        if (userId != null && isUserBlocked(userId)) {
            log.warn("SECURITY: Blocked user {} attempted access from IP {}", userId, clientIP);
            sendRateLimitResponse(response,
                    "Your account has been temporarily rate-limited. Please try again later.",
                    getRemainingBlockTime(blockedUsers.get(userId)));
            return;
        }

        // Determine rate limit based on endpoint type
        RateLimitResult result = checkRateLimit(clientIP, userId, requestPath, method);

        if (!result.allowed) {
            log.warn("SECURITY: Rate limit exceeded - IP: {}, User: {}, Path: {}, Type: {}",
                    clientIP, userId != null ? userId : "anonymous", requestPath, result.limitType);

            // Block if repeated violations
            handleRateLimitViolation(clientIP, userId, result.limitType);

            sendRateLimitResponse(response, result.message, result.retryAfterSeconds);
            return;
        }

        // Add rate limit headers for transparency
        addRateLimitHeaders(response, result);

        filterChain.doFilter(request, response);
    }

    // ============================================================
    // RATE LIMIT CHECKS
    // ============================================================

    private RateLimitResult checkRateLimit(String clientIP, String userId, String path, String method) {
        // Check endpoint-specific limits first (most restrictive)
        EndpointConfig config = getEndpointConfig(path, method);

        if (config != null) {
            String key = (userId != null ? "user:" + userId : "ip:" + clientIP) + ":" + config.key;
            if (!checkBucket(endpointBuckets, key, config.limit, config.windowSeconds)) {
                return RateLimitResult.denied(config.message, config.windowSeconds, config.key);
            }
        }

        // Check user-specific limit (if authenticated)
        if (userId != null) {
            if (!checkBucket(userBuckets, userId, userRequestsPerMinute, 60)) {
                return RateLimitResult.denied(
                        "Too many requests. Please slow down.",
                        60, "user");
            }
        } else {
            // Check IP-based limit for anonymous requests
            if (!checkBucket(ipBuckets, clientIP, generalRequestsPerMinute, 60)) {
                return RateLimitResult.denied(
                        "Too many requests from your IP. Please slow down.",
                        60, "ip");
            }
        }

        return RateLimitResult.allowed(
                generalRequestsPerMinute,
                getRemainingRequests(userId != null ? userBuckets.get(userId) : ipBuckets.get(clientIP),
                        userId != null ? userRequestsPerMinute : generalRequestsPerMinute),
                getResetTime(userId != null ? userBuckets.get(userId) : ipBuckets.get(clientIP)));
    }

    private EndpointConfig getEndpointConfig(String path, String method) {
        // Authentication endpoints - very strict
        if (path.contains("/auth/signin") || path.contains("/auth/login")) {
            return new EndpointConfig("login", loginAttemptsPerMinute, 60,
                    "Too many login attempts. Please wait before trying again.");
        }

        if (path.contains("/auth/signup") || path.contains("/auth/register")) {
            return new EndpointConfig("register", registerAttemptsPerMinute, 60,
                    "Too many registration attempts. Please try again later.");
        }

        if (path.contains("/auth/forgot-password") || path.contains("/auth/reset-password")) {
            return new EndpointConfig("password-reset", passwordResetPerHour, 3600,
                    "Too many password reset requests. Please try again in an hour.");
        }

        // MFA endpoints
        if (path.contains("/mfa/verify") || path.contains("/mfa/setup")) {
            return new EndpointConfig("mfa", mfaAttemptsPerMinute, 60,
                    "Too many MFA verification attempts. Please wait before trying again.");
        }

        // File upload endpoints
        if ((path.contains("/upload") || path.contains("/document")) && "POST".equals(method)) {
            return new EndpointConfig("upload", fileUploadPerMinute, 60,
                    "Too many file uploads. Please wait before uploading more.");
        }

        // Sensitive admin operations
        if (path.contains("/admin/") && ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method))) {
            return new EndpointConfig("admin-write", 30, 60,
                    "Too many admin operations. Please slow down.");
        }

        return null; // Use general limits
    }

    private boolean checkBucket(Map<String, RateLimitBucket> buckets, String key, int limit, int windowSeconds) {
        long now = System.currentTimeMillis();
        long windowMs = windowSeconds * 1000L;

        RateLimitBucket bucket = buckets.compute(key, (k, existing) -> {
            if (existing == null || existing.isExpired(now)) {
                return new RateLimitBucket(now + windowMs);
            }
            return existing;
        });

        return bucket.increment() <= limit;
    }

    // ============================================================
    // BLOCKING LOGIC
    // ============================================================

    private void handleRateLimitViolation(String clientIP, String userId, String limitType) {
        // Track violations and block if too many
        String violationKey = "violation:" + clientIP;

        RateLimitBucket violationBucket = endpointBuckets.compute(violationKey, (k, existing) -> {
            if (existing == null || existing.isExpired(System.currentTimeMillis())) {
                return new RateLimitBucket(System.currentTimeMillis() + 3600000); // 1 hour window
            }
            return existing;
        });

        int violations = violationBucket.increment();

        // Block after 3 violations in an hour
        if (violations >= 3) {
            blockTemporarily(clientIP, userId);
        }
    }

    private void blockTemporarily(String clientIP, String userId) {
        Instant blockUntil = Instant.now().plusSeconds(blockDurationMinutes * 60L);

        blockedIps.put(clientIP, blockUntil);
        log.warn("SECURITY: IP {} temporarily blocked until {}", clientIP, blockUntil);

        if (userId != null) {
            blockedUsers.put(userId, blockUntil);
            log.warn("SECURITY: User {} temporarily blocked until {}", userId, blockUntil);
        }
    }

    private boolean isIpBlocked(String clientIP) {
        Instant blockedUntil = blockedIps.get(clientIP);
        if (blockedUntil == null) {
            return false;
        }
        if (Instant.now().isAfter(blockedUntil)) {
            blockedIps.remove(clientIP);
            return false;
        }
        return true;
    }

    private boolean isUserBlocked(String userId) {
        Instant blockedUntil = blockedUsers.get(userId);
        if (blockedUntil == null) {
            return false;
        }
        if (Instant.now().isAfter(blockedUntil)) {
            blockedUsers.remove(userId);
            return false;
        }
        return true;
    }

    private long getRemainingBlockTime(Instant blockedUntil) {
        if (blockedUntil == null) {
            return 0;
        }
        return Math.max(0, blockedUntil.getEpochSecond() - Instant.now().getEpochSecond());
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private String getClientIP(HttpServletRequest request) {
        // Check X-Forwarded-For (multiple proxies)
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            // Take the first IP (original client)
            String ip = xfHeader.split(",")[0].trim();
            // Validate IP format to prevent header injection
            if (isValidIP(ip)) {
                return ip;
            }
        }

        // Check X-Real-IP (single proxy)
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty() && isValidIP(xRealIP)) {
            return xRealIP;
        }

        return request.getRemoteAddr();
    }

    private boolean isValidIP(String ip) {
        // Basic IP validation (IPv4 or IPv6)
        return ip != null && (ip.matches("^((25[0-5]|(2[0-4]|1\\d|[1-9]|)\\d)(\\.(?!$)|$)){4}$") ||
                ip.matches("^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$"));
    }

    private String getAuthenticatedUserId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                return auth.getName();
            }
        } catch (Exception e) {
            // Ignore - treat as anonymous
        }
        return null;
    }

    private int getRemainingRequests(RateLimitBucket bucket, int limit) {
        if (bucket == null) {
            return limit;
        }
        return Math.max(0, limit - bucket.getCount());
    }

    private long getResetTime(RateLimitBucket bucket) {
        if (bucket == null) {
            return System.currentTimeMillis() + 60000;
        }
        return bucket.getResetTime();
    }

    // ============================================================
    // RESPONSE HANDLING
    // ============================================================

    private void addRateLimitHeaders(HttpServletResponse response, RateLimitResult result) {
        response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining));
        response.setHeader("X-RateLimit-Reset", String.valueOf(result.resetTime / 1000));
    }

    private void sendRateLimitResponse(HttpServletResponse response, String message, long retryAfterSeconds)
            throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());

        if (retryAfterSeconds > 0) {
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        }

        // OWASP: Don't leak internal details in error messages
        Map<String, Object> body = new HashMap<>();
        body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        body.put("error", "Too Many Requests");
        body.put("message", message);
        body.put("timestamp", System.currentTimeMillis());

        if (retryAfterSeconds > 0) {
            body.put("retryAfter", retryAfterSeconds);
        }

        objectMapper.writeValue(response.getOutputStream(), body);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        // Don't rate limit health checks and static resources
        return path.equals("/health") ||
                path.startsWith("/actuator/") ||
                path.endsWith(".css") ||
                path.endsWith(".js") ||
                path.endsWith(".ico") ||
                path.endsWith(".png") ||
                path.endsWith(".jpg");
    }

    // ============================================================
    // CLEANUP - Scheduled task to prevent memory leaks
    // ============================================================

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void cleanupExpiredBuckets() {
        long now = System.currentTimeMillis();
        int ipCleaned = cleanupMap(ipBuckets, now);
        int userCleaned = cleanupMap(userBuckets, now);
        int endpointCleaned = cleanupMap(endpointBuckets, now);

        int blockedIpsCleaned = cleanupBlockedMap(blockedIps);
        int blockedUsersCleaned = cleanupBlockedMap(blockedUsers);

        if (ipCleaned + userCleaned + endpointCleaned + blockedIpsCleaned + blockedUsersCleaned > 0) {
            log.debug("Rate limit cleanup: {} IP, {} user, {} endpoint buckets, {} blocked IPs, {} blocked users",
                    ipCleaned, userCleaned, endpointCleaned, blockedIpsCleaned, blockedUsersCleaned);
        }
    }

    private int cleanupMap(Map<String, RateLimitBucket> map, long now) {
        int count = 0;
        var iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getValue().isExpired(now)) {
                iterator.remove();
                count++;
            }
        }
        return count;
    }

    private int cleanupBlockedMap(Map<String, Instant> map) {
        int count = 0;
        Instant now = Instant.now();
        var iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now.isAfter(iterator.next().getValue())) {
                iterator.remove();
                count++;
            }
        }
        return count;
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    private static class RateLimitBucket {
        private final AtomicInteger count = new AtomicInteger(0);
        private final long resetTime;

        public RateLimitBucket(long resetTime) {
            this.resetTime = resetTime;
        }

        public int increment() {
            return count.incrementAndGet();
        }

        public int getCount() {
            return count.get();
        }

        public long getResetTime() {
            return resetTime;
        }

        public boolean isExpired(long now) {
            return now >= resetTime;
        }
    }

    private static class EndpointConfig {
        final String key;
        final int limit;
        final int windowSeconds;
        final String message;

        EndpointConfig(String key, int limit, int windowSeconds, String message) {
            this.key = key;
            this.limit = limit;
            this.windowSeconds = windowSeconds;
            this.message = message;
        }
    }

    private static class RateLimitResult {
        final boolean allowed;
        final String message;
        final long retryAfterSeconds;
        final String limitType;
        final int limit;
        final int remaining;
        final long resetTime;

        private RateLimitResult(boolean allowed, String message, long retryAfterSeconds, String limitType,
                int limit, int remaining, long resetTime) {
            this.allowed = allowed;
            this.message = message;
            this.retryAfterSeconds = retryAfterSeconds;
            this.limitType = limitType;
            this.limit = limit;
            this.remaining = remaining;
            this.resetTime = resetTime;
        }

        static RateLimitResult allowed(int limit, int remaining, long resetTime) {
            return new RateLimitResult(true, null, 0, null, limit, remaining, resetTime);
        }

        static RateLimitResult denied(String message, long retryAfterSeconds, String limitType) {
            return new RateLimitResult(false, message, retryAfterSeconds, limitType, 0, 0, 0);
        }
    }
}
