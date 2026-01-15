package com.tradehub.marketplace.security;

import com.tradehub.marketplace.exception.TooManyRequestsException;
import com.tradehub.marketplace.security.MethodRateLimit;
import com.tradehub.marketplace.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Aspect for enforcing rate limits on methods annotated with @MethodRateLimit.
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class RateLimitAspect {

    private final Map<String, RateLimitBucket> buckets = new ConcurrentHashMap<>();
    private final AuditLogService auditLogService;

    @Before("@annotation(rateLimit)")
    public void checkRateLimit(JoinPoint joinPoint, MethodRateLimit rateLimit) {
        String key = generateKey(joinPoint);
        RateLimitBucket bucket = buckets.computeIfAbsent(key, k -> new RateLimitBucket());

        synchronized (bucket) {
            LocalDateTime now = LocalDateTime.now();
            if (bucket.getResetTime().isBefore(now)) {
                bucket.setCount(new AtomicInteger(0));
                bucket.setResetTime(now.plusSeconds(rateLimit.window()));
            }

            if (bucket.getCount().incrementAndGet() > rateLimit.requests()) {
                String ip = getClientIP();
                String endpoint = joinPoint.getSignature().toShortString();

                log.warn("Rate limit exceeded for IP: {} on endpoint: {}", ip, endpoint);
                auditLogService.logRateLimitExceeded(ip, endpoint);

                throw new TooManyRequestsException("Too many requests. Please try again in " +
                        java.time.Duration.between(now, bucket.getResetTime()).getSeconds() + " seconds.");
            }
        }
    }

    @Before("@annotation(rateLimit)")
    public void checkRateLimitV2(JoinPoint joinPoint, RateLimit rateLimit) {
        String key = generateKey(joinPoint);
        RateLimitBucket bucket = buckets.computeIfAbsent(key, k -> new RateLimitBucket());

        synchronized (bucket) {
            LocalDateTime now = LocalDateTime.now();
            if (bucket.getResetTime().isBefore(now)) {
                bucket.setCount(new AtomicInteger(0));
                bucket.setResetTime(now.plusSeconds(rateLimit.windowSeconds()));
            }

            int limit = rateLimit.limit();
            if (limit == 10 && rateLimit.requests() != 10) {
                limit = rateLimit.requests();
            }

            if (bucket.getCount().incrementAndGet() > limit) {
                String ip = getClientIP();
                String endpoint = joinPoint.getSignature().toShortString();

                log.warn("Rate limit exceeded for IP: {} on endpoint: {}", ip, endpoint);
                auditLogService.logRateLimitExceeded(ip, endpoint);

                throw new TooManyRequestsException("Too many requests. Please try again in " +
                        java.time.Duration.between(now, bucket.getResetTime()).getSeconds() + " seconds.");
            }
        }
    }

    private String generateKey(JoinPoint joinPoint) {
        String ip = getClientIP();
        String methodName = joinPoint.getSignature().toLongString();
        return ip + ":" + methodName;
    }

    private String getClientIP() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null)
            return "unknown";
        HttpServletRequest request = attrs.getRequest();
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Data
    private static class RateLimitBucket {
        private AtomicInteger count = new AtomicInteger(0);
        private LocalDateTime resetTime = LocalDateTime.now();
    }
}
