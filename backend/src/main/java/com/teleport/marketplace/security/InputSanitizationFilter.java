package com.teleport.marketplace.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Input sanitization filter to prevent XSS, SQL Injection, and other attacks.
 * CRITICAL: This filter runs before any controller processing.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@Slf4j
@SuppressWarnings({ "unused", "null" })
public class InputSanitizationFilter extends OncePerRequestFilter {

    // SQL Injection patterns
    private static final List<Pattern> SQL_INJECTION_PATTERNS = Arrays.asList(
            Pattern.compile("(?i)('\\s*(OR|AND)\\s+')", Pattern.CASE_INSENSITIVE),
            Pattern.compile(
                    "(?i)(\\b(SELECT|INSERT|UPDATE|DELETE|DROP|CREATE|ALTER|TRUNCATE|EXEC|UNION)\\b.*\\b(FROM|INTO|TABLE|DATABASE|WHERE)\\b)",
                    Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)(--\\s*$|#\\s*$)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)(;\\s*(DROP|DELETE|TRUNCATE|ALTER))", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)(\\bUNION\\b.*\\bSELECT\\b)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)('\\s*;\\s*--)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)(1\\s*=\\s*1)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)('\\s*OR\\s*'[^']*'\\s*=\\s*')", Pattern.CASE_INSENSITIVE));

    // XSS patterns
    private static final List<Pattern> XSS_PATTERNS = Arrays.asList(
            Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("on\\w+\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<iframe[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<object[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<embed[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<img[^>]+src\\s*=\\s*['\"]?javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\beval\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("data\\s*:\\s*text/html", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<svg[^>]*onload", Pattern.CASE_INSENSITIVE));

    // Path traversal patterns
    private static final List<Pattern> PATH_TRAVERSAL_PATTERNS = Arrays.asList(
            Pattern.compile("\\.\\./"),
            Pattern.compile("\\.\\.\\\\"),
            Pattern.compile("%2e%2e[%/\\\\]", Pattern.CASE_INSENSITIVE),
            Pattern.compile("%252e%252e", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\.\\.%2f", Pattern.CASE_INSENSITIVE),
            Pattern.compile("%2e%2e%2f", Pattern.CASE_INSENSITIVE));

    // Command injection patterns
    private static final List<Pattern> COMMAND_INJECTION_PATTERNS = Arrays.asList(
            Pattern.compile("[;&|`$]"),
            Pattern.compile("\\$\\("),
            Pattern.compile("`[^`]*`"),
            Pattern.compile("\\|\\|"),
            Pattern.compile("&&"));

    // LDAP injection patterns
    private static final List<Pattern> LDAP_INJECTION_PATTERNS = Arrays.asList(
            Pattern.compile("[()\\\\*]"),
            Pattern.compile("\\x00"),
            Pattern.compile("\\x0a"),
            Pattern.compile("\\x0d"));

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Skip for multipart requests (file uploads are handled separately)
        if (request.getContentType() != null && request.getContentType().contains("multipart/form-data")) {
            filterChain.doFilter(request, response);
            return;
        }

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        try {
            // Check URL path
            String requestPath = request.getRequestURI();
            if (containsMaliciousPattern(requestPath, PATH_TRAVERSAL_PATTERNS, "Path Traversal")) {
                sendSecurityError(response, "Invalid request path");
                return;
            }

            // Check query parameters
            String queryString = request.getQueryString();
            if (queryString != null) {
                if (containsAnyMaliciousPattern(queryString)) {
                    log.warn("Malicious query parameter detected from IP: {}", getClientIP(request));
                    sendSecurityError(response, "Invalid request parameters");
                    return;
                }
            }

            // Check headers for common attacks
            if (containsMaliciousHeaders(request)) {
                sendSecurityError(response, "Invalid request headers");
                return;
            }

            filterChain.doFilter(wrappedRequest, wrappedResponse);

            // Check request body after processing (for logging/auditing)
            byte[] requestBody = wrappedRequest.getContentAsByteArray();
            if (requestBody.length > 0) {
                String body = new String(requestBody, StandardCharsets.UTF_8);
                if (containsAnyMaliciousPattern(body)) {
                    log.warn("Malicious request body detected from IP: {} - Path: {}",
                            getClientIP(request), requestPath);
                    // Note: Request already processed, log for audit
                }
            }

        } finally {
            wrappedResponse.copyBodyToResponse();
        }
    }

    private boolean containsAnyMaliciousPattern(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        return containsMaliciousPattern(input, SQL_INJECTION_PATTERNS, "SQL Injection") ||
                containsMaliciousPattern(input, XSS_PATTERNS, "XSS") ||
                containsMaliciousPattern(input, PATH_TRAVERSAL_PATTERNS, "Path Traversal") ||
                containsMaliciousPattern(input, COMMAND_INJECTION_PATTERNS, "Command Injection");
    }

    private boolean containsMaliciousPattern(String input, List<Pattern> patterns, String attackType) {
        for (Pattern pattern : patterns) {
            if (pattern.matcher(input).find()) {
                log.warn("{} attempt detected: {}", attackType,
                        input.length() > 100 ? input.substring(0, 100) + "..." : input);
                return true;
            }
        }
        return false;
    }

    private boolean containsMaliciousHeaders(HttpServletRequest request) {
        // Check User-Agent for common attack tools
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null) {
            String lowerUA = userAgent.toLowerCase();
            if (lowerUA.contains("sqlmap") || lowerUA.contains("nikto") ||
                    lowerUA.contains("nmap") || lowerUA.contains("burp") ||
                    lowerUA.contains("acunetix") || lowerUA.contains("nessus")) {
                log.warn("Security scanner detected: {}", userAgent);
                return true;
            }
        }

        // Check for suspicious content-type manipulation
        String contentType = request.getHeader("Content-Type");
        if (contentType != null && contentType.contains("../")) {
            return true;
        }

        // Check for HTTP header injection
        String referer = request.getHeader("Referer");
        if (referer != null && (referer.contains("\r") || referer.contains("\n"))) {
            return true;
        }

        return false;
    }

    private void sendSecurityError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + message + "\", \"status\": 400}");
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        // Don't filter static resources
        return path.startsWith("/static/") ||
                path.startsWith("/favicon") ||
                path.startsWith("/actuator/health");
    }
}
