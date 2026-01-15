package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity for storing security-specific events.
 */
@Entity
@Table(name = "security_events", indexes = {
        @Index(name = "idx_security_ip", columnList = "ip_address"),
        @Index(name = "idx_security_event", columnList = "event_type"),
        @Index(name = "idx_security_timestamp", columnList = "timestamp"),
        @Index(name = "idx_security_severity", columnList = "severity")
})
public class SecurityEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private SecurityEventType eventType;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_email", length = 100)
    private String userEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "request_path", length = 500)
    private String requestPath;

    @Column(name = "request_method", length = 10)
    private String requestMethod;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "additional_data", columnDefinition = "TEXT")
    private String additionalData;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "is_resolved")
    private Boolean isResolved;

    @Column(name = "resolved_by")
    private Long resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolution_notes", length = 500)
    private String resolutionNotes;

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
        if (isResolved == null) {
            isResolved = false;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SecurityEventType getEventType() {
        return eventType;
    }

    public void setEventType(SecurityEventType t) {
        this.eventType = t;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity s) {
        this.severity = s;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ip) {
        this.ipAddress = ip;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String email) {
        this.userEmail = email;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User u) {
        this.user = u;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String ua) {
        this.userAgent = ua;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public void setRequestPath(String path) {
        this.requestPath = path;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String method) {
        this.requestMethod = method;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String d) {
        this.description = d;
    }

    public String getAdditionalData() {
        return additionalData;
    }

    public void setAdditionalData(String data) {
        this.additionalData = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime t) {
        this.timestamp = t;
    }

    public Boolean getIsResolved() {
        return isResolved;
    }

    public void setIsResolved(Boolean r) {
        this.isResolved = r;
    }

    public Long getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(Long r) {
        this.resolvedBy = r;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime t) {
        this.resolvedAt = t;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String n) {
        this.resolutionNotes = n;
    }

    public static SecurityEventBuilder builder() {
        return new SecurityEventBuilder();
    }

    public static class SecurityEventBuilder {
        private SecurityEvent e = new SecurityEvent();

        public SecurityEventBuilder eventType(SecurityEventType t) {
            e.eventType = t;
            return this;
        }

        public SecurityEventBuilder severity(Severity s) {
            e.severity = s;
            return this;
        }

        public SecurityEventBuilder ipAddress(String ip) {
            e.ipAddress = ip;
            return this;
        }

        public SecurityEventBuilder userEmail(String email) {
            e.userEmail = email;
            return this;
        }

        public SecurityEventBuilder user(User u) {
            e.user = u;
            return this;
        }

        public SecurityEventBuilder userAgent(String ua) {
            e.userAgent = ua;
            return this;
        }

        public SecurityEventBuilder requestPath(String path) {
            e.requestPath = path;
            return this;
        }

        public SecurityEventBuilder requestMethod(String method) {
            e.requestMethod = method;
            return this;
        }

        public SecurityEventBuilder description(String d) {
            e.description = d;
            return this;
        }

        public SecurityEventBuilder additionalData(String data) {
            e.additionalData = data;
            return this;
        }

        public SecurityEventBuilder timestamp(LocalDateTime t) {
            e.timestamp = t;
            return this;
        }

        public SecurityEvent build() {
            return e;
        }
    }

    public enum SecurityEventType {
        BRUTE_FORCE_ATTEMPT,
        INVALID_TOKEN,
        TOKEN_REUSE_ATTEMPT,
        SUSPICIOUS_LOGIN_LOCATION,
        MULTIPLE_FAILED_LOGINS,
        PASSWORD_SPRAY_DETECTED,
        RATE_LIMIT_EXCEEDED,
        UNAUTHORIZED_ACCESS,
        SQL_INJECTION_ATTEMPT,
        XSS_ATTEMPT,
        CSRF_VIOLATION,
        SUSPICIOUS_FILE_UPLOAD,
        DATA_SCRAPING_DETECTED,
        ACCOUNT_TAKEOVER_ATTEMPT,
        PRIVILEGE_ESCALATION_ATTEMPT,
        API_ABUSE,
        INVALID_INPUT_DETECTED,
        MALICIOUS_PAYLOAD,
        ACCOUNT_FLAGGED
    }

    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}
