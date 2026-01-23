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
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate limiting filter to prevent brute-force and DDoS attacks.
 * Uses a sliding window algorithm for accurate rate limiting.
 */
@SuppressWarnings({"null"})
@Component
@Slf4j
public class RateLimitingFilter extends OncePerRequestFilter {
    
    @Value("${security.rate-limit.requests-per-minute:60}")
    private int requestsPerMinute;
    
    @Value("${security.rate-limit.login-attempts-per-minute:5}")
    private int loginAttemptsPerMinute;
    
    @Value("${security.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;
    
    // Store request counts per IP
    private final Map<String, RateLimitBucket> ipBuckets = new ConcurrentHashMap<>();
    
    // Store login attempts per IP
    private final Map<String, RateLimitBucket> loginBuckets = new ConcurrentHashMap<>();
    
    // Blocked IPs (temporary ban)
    private final Map<String, Instant> blockedIps = new ConcurrentHashMap<>();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        if (!rateLimitEnabled) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String clientIP = getClientIP(request);
        String requestPath = request.getRequestURI();
        
        // Check if IP is temporarily blocked
        if (isBlocked(clientIP)) {
            sendRateLimitResponse(response, "Too many requests. Please try again later.", 0);
            return;
        }
        
        // Apply stricter limits for authentication endpoints
        if (isAuthEndpoint(requestPath)) {
            if (!checkLoginRateLimit(clientIP)) {
                log.warn("Login rate limit exceeded for IP: {}", clientIP);
                blockTemporarily(clientIP);
                sendRateLimitResponse(response, "Too many login attempts. Please try again in 15 minutes.", 0);
                return;
            }
        }
        
        // Apply general rate limit
        if (!checkGeneralRateLimit(clientIP)) {
            log.warn("General rate limit exceeded for IP: {}", clientIP);
            sendRateLimitResponse(response, "Rate limit exceeded. Please slow down.", getRemainingTime(clientIP));
            return;
        }
        
        // Add rate limit headers
        RateLimitBucket bucket = ipBuckets.get(clientIP);
        if (bucket != null) {
            response.setHeader("X-RateLimit-Limit", String.valueOf(requestsPerMinute));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, requestsPerMinute - bucket.getCount())));
            response.setHeader("X-RateLimit-Reset", String.valueOf(bucket.getResetTime()));
        }
        
        filterChain.doFilter(request, response);
    }
    
    private boolean checkGeneralRateLimit(String clientIP) {
        return checkRateLimit(ipBuckets, clientIP, requestsPerMinute);
    }
    
    private boolean checkLoginRateLimit(String clientIP) {
        return checkRateLimit(loginBuckets, clientIP, loginAttemptsPerMinute);
    }
    
    private boolean checkRateLimit(Map<String, RateLimitBucket> buckets, String clientIP, int limit) {
        long now = System.currentTimeMillis();
        
        RateLimitBucket bucket = buckets.compute(clientIP, (key, existing) -> {
            if (existing == null || existing.isExpired(now)) {
                return new RateLimitBucket(now + 60000); // 1 minute window
            }
            return existing;
        });
        
        return bucket.increment() <= limit;
    }
    
    private boolean isBlocked(String clientIP) {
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
    
    private void blockTemporarily(String clientIP) {
        // Block for 15 minutes
        blockedIps.put(clientIP, Instant.now().plusSeconds(900));
        log.warn("IP temporarily blocked: {}", clientIP);
    }
    
    private long getRemainingTime(String clientIP) {
        RateLimitBucket bucket = ipBuckets.get(clientIP);
        if (bucket != null) {
            return Math.max(0, bucket.getResetTime() - System.currentTimeMillis()) / 1000;
        }
        return 60;
    }
    
    private boolean isAuthEndpoint(String path) {
        return path.startsWith("/api/auth/login") ||
               path.startsWith("/api/auth/register") ||
               path.startsWith("/api/auth/forgot-password");
    }
    
    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty()) {
            return xRealIP;
        }
        
        return request.getRemoteAddr();
    }
    
    private void sendRateLimitResponse(HttpServletResponse response, String message, long retryAfter) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        
        if (retryAfter > 0) {
            response.setHeader("Retry-After", String.valueOf(retryAfter));
        }
        
        Map<String, Object> body = new HashMap<>();
        body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        body.put("error", "Too Many Requests");
        body.put("message", message);
        body.put("retryAfter", retryAfter);
        
        objectMapper.writeValue(response.getOutputStream(), body);
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        // Don't rate limit health checks
        return path.equals("/health") || path.equals("/actuator/health");
    }
    
    /**
     * Bucket for tracking request counts with expiration.
     */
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
    
    /**
     * Cleanup old buckets periodically (call from scheduled task).
     */
    public void cleanupExpiredBuckets() {
        long now = System.currentTimeMillis();
        ipBuckets.entrySet().removeIf(entry -> entry.getValue().isExpired(now));
        loginBuckets.entrySet().removeIf(entry -> entry.getValue().isExpired(now));
        blockedIps.entrySet().removeIf(entry -> Instant.now().isAfter(entry.getValue()));
    }
}
