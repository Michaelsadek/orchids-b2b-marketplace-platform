package com.teleport.marketplace.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class RateLimitFilter implements Filter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> authBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> rfqBuckets = new ConcurrentHashMap<>();

    private static final int GENERAL_REQUESTS_PER_MINUTE = 100;
    private static final int AUTH_REQUESTS_PER_MINUTE = 10;
    private static final int RFQ_REQUESTS_PER_MINUTE = 20;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = getClientIp(httpRequest);
        String path = httpRequest.getRequestURI();

        Bucket bucket;
        String bucketType;

        if (path.contains("/auth/login") || path.contains("/auth/register")) {
            bucket = authBuckets.computeIfAbsent(clientIp, this::createAuthBucket);
            bucketType = "auth";
        } else if (path.contains("/rfq")) {
            bucket = rfqBuckets.computeIfAbsent(clientIp, this::createRfqBucket);
            bucketType = "rfq";
        } else {
            bucket = buckets.computeIfAbsent(clientIp, this::createGeneralBucket);
            bucketType = "general";
        }

        if (bucket.tryConsume(1)) {
            httpResponse.setHeader("X-RateLimit-Remaining", String.valueOf(bucket.getAvailableTokens()));
            chain.doFilter(request, response);
        } else {
            log.warn("Rate limit exceeded for IP: {} on {} endpoint", clientIp, bucketType);
            httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            httpResponse.setContentType("application/json");
            httpResponse.getWriter()
                    .write("{\"error\":\"Rate limit exceeded. Please try again later.\",\"retryAfter\":60}");
        }
    }

    private Bucket createGeneralBucket(String key) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(GENERAL_REQUESTS_PER_MINUTE)
                .refillIntervally(GENERAL_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private Bucket createAuthBucket(String key) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(AUTH_REQUESTS_PER_MINUTE)
                .refillIntervally(AUTH_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private Bucket createRfqBucket(String key) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(RFQ_REQUESTS_PER_MINUTE)
                .refillIntervally(RFQ_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
