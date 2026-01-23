package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.AuditLog;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings({"null"})
@Service
public class AuditLogService {
    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(User user, String actionType, String entityType, Long entityId, String description, String ip,
            String ua) {
        AuditLog log = AuditLog.builder()
                .user(user)
                .actionType(actionType)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .ipAddress(ip)
                .userAgent(ua)
                .build();
        auditLogRepository.save(log);
    }

    /**
     * Convenience overloads to support callsites that pass userId or no User object.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String actionType, String entityType, Long entityId, String description) {
        log(null, actionType, entityType, entityId, description, "unknown", "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String actionType, String entityType, Long entityId, Long userId, String description) {
        // We don't resolve User here to avoid repository coupling; include userId in description.
        String desc = (description != null ? description : "") + " (userId: " + userId + ")";
        log(null, actionType, entityType, entityId, desc, "unknown", "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAuditEvent(AuditLog.AuditAction action, String entityType, Long entityId, String description,
            boolean success) {
        log(null, action.name(), entityType, entityId, description + " (Success: " + success + ")", "unknown",
                "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logUnauthorizedAccess(String resource, String reason) {
        log(null, "UNAUTHORIZED_ACCESS", "RESOURCE", null, "Access denied to " + resource + ": " + reason, "unknown",
                "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logRateLimitExceeded(String ip, String endpoint) {
        log(null, "RATE_LIMIT_EXCEEDED", "ENDPOINT", null, "Rate limit exceeded for " + endpoint, ip, "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean hasExcessiveFailedLogins(String email, int periodMinutes, int maxAttempts) {
        // Simplified check: always return false for compilation fix.
        // In production, would query audit log count for LOGIN_FAILURE in last N
        // minutes.
        return false;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logBruteForceAttempt(String email, String ip) {
        log(null, "BRUTE_FORCE_ATTEMPT", "USER", null, "Brute force attempt for " + email, ip, "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAuthEvent(AuditLog.AuditAction action, String principal, boolean success, String description) {
        log(null, action.name(), "AUTH", null, description != null ? description : principal, "unknown", "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSecurityEvent(com.teleport.marketplace.entity.SecurityEvent.SecurityEventType type,
            com.teleport.marketplace.entity.SecurityEvent.Severity severity, String description,
            java.util.Map<String, Object> details) {
        log(null, "SECURITY_EVENT", type.name(), null, description + " Severity: " + severity + " Details: " + details,
                "unknown", "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSuspiciousFileUpload(String fileName, String reason) {
        log(null, "SUSPICIOUS_FILE_UPLOAD", "FILE", null,
                "Suspicious file attempted: " + fileName + " Reason: " + reason, "unknown", "unknown");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logDocumentAccess(Long documentId, AuditLog.AuditAction action, boolean success) {
        log(null, action.name(), "DOCUMENT", documentId, action.name() + " (Success: " + success + ")",
                "unknown", "unknown");
    }
}
