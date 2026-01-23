package com.teleport.marketplace.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter that adds security context to logs and tracks request metadata.
 * Implements audit trail for security events.
 */
@SuppressWarnings({"null"})
@Component
@RequiredArgsConstructor
@Slf4j
public class SecurityAuditFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        // Generate unique request ID for tracing
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        
        // Add request context to MDC for logging
        MDC.put("requestId", requestId);
        MDC.put("clientIP", getClientIP(request));
        MDC.put("requestPath", request.getRequestURI());
        MDC.put("httpMethod", request.getMethod());
        MDC.put("userAgent", request.getHeader("User-Agent"));
        
        // Add request ID to response header
        response.setHeader("X-Request-ID", requestId);
        
        long startTime = System.currentTimeMillis();
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            
            // Add user context if authenticated
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                MDC.put("userId", auth.getName());
            }
            
            // Log request completion
            int status = response.getStatus();
            if (status >= 400) {
                log.warn("Request completed: {} {} - Status: {} - Duration: {}ms",
                    request.getMethod(), request.getRequestURI(), status, duration);
            } else {
                log.debug("Request completed: {} {} - Status: {} - Duration: {}ms",
                    request.getMethod(), request.getRequestURI(), status, duration);
            }
            
            // Log security-sensitive endpoints
            if (isSecuritySensitiveEndpoint(request.getRequestURI())) {
                log.info("Security endpoint accessed: {} {} - Status: {} - IP: {}",
                    request.getMethod(), request.getRequestURI(), status, getClientIP(request));
            }
            
            // Clean up MDC
            MDC.clear();
        }
    }
    
    private boolean isSecuritySensitiveEndpoint(String path) {
        return path.startsWith("/api/auth/") ||
               path.contains("/admin/") ||
               path.contains("/documents/") ||
               path.contains("/verify") ||
               path.contains("/password");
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
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        // Skip for static resources and health checks
        return path.startsWith("/static/") ||
               path.startsWith("/favicon") ||
               path.equals("/health");
    }
}
