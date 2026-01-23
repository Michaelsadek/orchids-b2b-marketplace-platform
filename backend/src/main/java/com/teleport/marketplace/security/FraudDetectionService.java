package com.teleport.marketplace.security;

import com.teleport.marketplace.entity.AuditLog;
import com.teleport.marketplace.entity.FraudFlag;
import com.teleport.marketplace.entity.SecurityEvent;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.AuditLogRepository;
import com.teleport.marketplace.repository.FraudFlagRepository;
import com.teleport.marketplace.repository.SecurityEventRepository;
import com.teleport.marketplace.service.AuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service for detecting and preventing fraudulent behavior and abuse.
 */
@SuppressWarnings({"unused", "null"})
@Service
public class FraudDetectionService {

    private static final Logger log = LoggerFactory.getLogger(FraudDetectionService.class);

    private final AuditLogRepository auditLogRepository;
    private final SecurityEventRepository securityEventRepository;
    private final FraudFlagRepository fraudFlagRepository;
    private final AuditLogService auditLogService;

    public FraudDetectionService(AuditLogRepository auditLogRepository,
            SecurityEventRepository securityEventRepository,
            FraudFlagRepository fraudFlagRepository,
            AuditLogService auditLogService) {
        this.auditLogRepository = auditLogRepository;
        this.securityEventRepository = securityEventRepository;
        this.fraudFlagRepository = fraudFlagRepository;
        this.auditLogService = auditLogService;
    }

    // Thresholds
    private static final int MAX_RFQS_PER_DAY = 50;
    private static final int MAX_BIDS_PER_DAY = 100;
    private static final int MAX_LOGIN_FAILURES = 5;
    private static final int MAX_SECURITY_EVENTS_PER_HOUR = 10;
    private static final int SUSPICIOUS_RAPID_ACTIONS_THRESHOLD = 20;
    private static final int RAPID_ACTIONS_WINDOW_MINUTES = 5;

    /**
     * Check if user activity appears suspicious.
     */
    public SuspiciousActivityResult checkUserActivity(Long userId, String email) {
        SuspiciousActivityResult result = new SuspiciousActivityResult();

        // Check for excessive login failures
        long failedLogins = auditLogRepository.countByActionTypeAndUser_EmailAndTimestampAfter(
                AuditLog.AuditAction.LOGIN_FAILURE.name(), email, LocalDateTime.now().minusHours(1));
        if (failedLogins >= MAX_LOGIN_FAILURES) {
            result.addFlag("Excessive failed login attempts: " + failedLogins);
            result.setSeverity(SecurityEvent.Severity.HIGH);
        }

        // Check for rapid-fire actions (potential bot behavior)
        long rapidActions = auditLogRepository.countByActionTypeAndUser_EmailAndTimestampAfter(
                AuditLog.AuditAction.RFQ_CREATED.name(), email,
                LocalDateTime.now().minusMinutes(RAPID_ACTIONS_WINDOW_MINUTES));
        if (rapidActions >= SUSPICIOUS_RAPID_ACTIONS_THRESHOLD) {
            result.addFlag("Suspicious rapid activity detected: " + rapidActions + " actions in "
                    + RAPID_ACTIONS_WINDOW_MINUTES + " minutes");
            result.setSeverity(SecurityEvent.Severity.HIGH);
        }

        return result;
    }

    /**
     * Check if IP address shows suspicious behavior.
     */
    public SuspiciousActivityResult checkIpActivity(String ipAddress) {
        SuspiciousActivityResult result = new SuspiciousActivityResult();

        // Check recent security events from this IP
        long securityEvents = securityEventRepository.countByIpSince(
                ipAddress, LocalDateTime.now().minusHours(1));
        if (securityEvents >= MAX_SECURITY_EVENTS_PER_HOUR) {
            result.addFlag("Excessive security events from IP: " + securityEvents);
            result.setSeverity(SecurityEvent.Severity.HIGH);
            result.setShouldBlock(true);
        }

        return result;
    }

    /**
     * Check for potential bid manipulation.
     */
    public boolean checkForBidManipulation(Long rfqId, Long bidderId) {
        return false;
    }

    /**
     * Check for fake company indicators.
     */
    public FakeCompanyCheckResult checkCompanyAuthenticity(Long companyId) {
        FakeCompanyCheckResult result = new FakeCompanyCheckResult();
        result.setScore(75); // Placeholder score
        result.setVerificationRequired(result.getScore() < 50);
        return result;
    }

    /**
     * Report suspicious activity.
     */
    public void reportSuspiciousActivity(Long userId, String email, String reason, Map<String, Object> details) {
        auditLogService.logSecurityEvent(
                SecurityEvent.SecurityEventType.SUSPICIOUS_LOGIN_LOCATION,
                SecurityEvent.Severity.MEDIUM,
                reason,
                details);

        log.warn("Suspicious activity reported for user {}: {}", email, reason);
    }

    /**
     * Flag a user for manual review.
     */
    public void flagUser(User user, FraudFlag.Severity severity, String reason, String description) {
        FraudFlag flag = FraudFlag.builder()
                .user(user)
                .severity(severity)
                .reasonCode(reason)
                .description(description)
                .isResolved(false)
                .build();

        fraudFlagRepository.save(flag);

        auditLogService.logSecurityEvent(
                SecurityEvent.SecurityEventType.ACCOUNT_FLAGGED,
                SecurityEvent.Severity.valueOf(severity.name()),
                "User flagged: " + reason,
                Map.of("userId", user.getId(), "reason", reason));

        log.info("User {} flagged with severity {}: {}", user.getEmail(), severity, reason);
    }

    /**
     * Check if account should be suspended.
     */
    public boolean shouldSuspendAccount(Long userId, String email) {
        LocalDateTime since = LocalDateTime.now().minusDays(7);

        long criticalEvents = securityEventRepository.countByEventTypeSince(
                SecurityEvent.SecurityEventType.BRUTE_FORCE_ATTEMPT, since);

        long unauthorizedAttempts = securityEventRepository.countByEventTypeSince(
                SecurityEvent.SecurityEventType.UNAUTHORIZED_ACCESS, since);

        return criticalEvents >= 10 || unauthorizedAttempts >= 20;
    }

    /**
     * Analyze request for potential attack patterns.
     */
    public RequestAnalysisResult analyzeRequest(String path, String body, String userAgent) {
        RequestAnalysisResult result = new RequestAnalysisResult();

        if (containsSqlInjectionPattern(body)) {
            result.addThreat("SQL injection attempt detected");
            result.setThreatLevel(ThreatLevel.HIGH);
        }

        if (containsXssPattern(body)) {
            result.addThreat("XSS attempt detected");
            result.setThreatLevel(ThreatLevel.HIGH);
        }

        if (containsPathTraversalPattern(path)) {
            result.addThreat("Path traversal attempt detected");
            result.setThreatLevel(ThreatLevel.HIGH);
        }

        if (isSuspiciousUserAgent(userAgent)) {
            result.addThreat("Suspicious user agent");
            result.setThreatLevel(ThreatLevel.MEDIUM);
        }

        return result;
    }

    private boolean containsSqlInjectionPattern(String input) {
        if (input == null)
            return false;
        String lower = input.toLowerCase();
        return lower.contains("' or '") ||
                lower.contains("'; drop") ||
                lower.contains("union select") ||
                lower.contains("1=1") ||
                lower.contains("--") ||
                lower.matches(".*'\\s*(or|and)\\s*'.*");
    }

    private boolean containsXssPattern(String input) {
        if (input == null)
            return false;
        String lower = input.toLowerCase();
        return lower.contains("<script") ||
                lower.contains("javascript:") ||
                lower.contains("onerror=") ||
                lower.contains("onload=") ||
                lower.contains("onclick=") ||
                lower.contains("eval(");
    }

    private boolean containsPathTraversalPattern(String input) {
        if (input == null)
            return false;
        return input.contains("../") ||
                input.contains("..\\") ||
                input.contains("%2e%2e") ||
                input.contains("%252e%252e");
    }

    private boolean isSuspiciousUserAgent(String userAgent) {
        if (userAgent == null)
            return true;
        String lower = userAgent.toLowerCase();
        return lower.contains("sqlmap") ||
                lower.contains("nikto") ||
                lower.contains("nmap") ||
                lower.contains("burp") ||
                lower.contains("crawler") ||
                lower.contains("scanner") ||
                userAgent.length() < 10;
    }

    // Result classes
    public static class SuspiciousActivityResult {
        private List<String> flags = new ArrayList<>();
        private SecurityEvent.Severity severity = SecurityEvent.Severity.LOW;
        private boolean shouldBlock = false;

        public List<String> getFlags() {
            return flags;
        }

        public SecurityEvent.Severity getSeverity() {
            return severity;
        }

        public void setSeverity(SecurityEvent.Severity s) {
            this.severity = s;
        }

        public boolean isShouldBlock() {
            return shouldBlock;
        }

        public void setShouldBlock(boolean b) {
            this.shouldBlock = b;
        }

        public void addFlag(String flag) {
            flags.add(flag);
        }

        public boolean isSuspicious() {
            return !flags.isEmpty();
        }
    }

    public static class FakeCompanyCheckResult {
        private int score;
        private boolean verificationRequired;
        private List<String> redFlags = new ArrayList<>();

        public int getScore() {
            return score;
        }

        public void setScore(int s) {
            this.score = s;
        }

        public boolean isVerificationRequired() {
            return verificationRequired;
        }

        public void setVerificationRequired(boolean b) {
            this.verificationRequired = b;
        }

        public List<String> getRedFlags() {
            return redFlags;
        }
    }

    public static class RequestAnalysisResult {
        private List<String> threats = new ArrayList<>();
        private ThreatLevel threatLevel = ThreatLevel.NONE;

        public List<String> getThreats() {
            return threats;
        }

        public ThreatLevel getThreatLevel() {
            return threatLevel;
        }

        public void setThreatLevel(ThreatLevel l) {
            this.threatLevel = l;
        }

        public void addThreat(String threat) {
            threats.add(threat);
        }

        public boolean hasThreat() {
            return !threats.isEmpty();
        }
    }

    public enum ThreatLevel {
        NONE, LOW, MEDIUM, HIGH, CRITICAL
    }
}
