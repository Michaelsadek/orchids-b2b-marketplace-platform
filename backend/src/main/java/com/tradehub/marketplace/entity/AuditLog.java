package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String actionType;

    private String entityType;
    private Long entityId;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String ipAddress;

    @Column(columnDefinition = "TEXT")
    private String userAgent;

    @CreationTimestamp
    private LocalDateTime timestamp;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public static AuditLogBuilder builder() {
        return new AuditLogBuilder();
    }

    public static class AuditLogBuilder {
        private AuditLog log = new AuditLog();

        public AuditLogBuilder user(User u) {
            log.user = u;
            return this;
        }

        public AuditLogBuilder actionType(String a) {
            log.actionType = a;
            return this;
        }

        public AuditLogBuilder entityType(String e) {
            log.entityType = e;
            return this;
        }

        public AuditLogBuilder entityId(Long id) {
            log.entityId = id;
            return this;
        }

        public AuditLogBuilder description(String d) {
            log.description = d;
            return this;
        }

        public AuditLogBuilder ipAddress(String ip) {
            log.ipAddress = ip;
            return this;
        }

        public AuditLogBuilder userAgent(String ua) {
            log.userAgent = ua;
            return this;
        }

        public AuditLog build() {
            return log;
        }
    }

    public enum AuditAction {
        LOGIN, LOGOUT, CREATE, UPDATE, DELETE, VIEW, EXPORT,
        FAILED_LOGIN,
        ACCOUNT_LOCKED, ACCOUNT_UNLOCKED,

        // Auth
        LOGIN_SUCCESS, LOGIN_FAILURE, TOKEN_REFRESH,

        // User
        USER_CREATED, USER_UPDATED, USER_DELETED,

        // RFQ
        RFQ_CREATED, RFQ_UPDATED, RFQ_CANCELLED,

        // Bid
        BID_SUBMITTED, BID_ACCEPTED, BID_REJECTED,

        // Document
        DOCUMENT_UPLOADED, DOCUMENT_ACCESS_DENIED, DOCUMENT_DOWNLOADED,
        DOCUMENT_DELETED, DOCUMENT_SHARED,

        // Dispute
        DISPUTE_OPENED, DISPUTE_RESOLVED, DISPUTE_ESCALATED,

        // KYB
        KYB_INITIATED, KYB_SUBMITTED, KYB_APPROVED, KYB_REJECTED,

        // GDPR
        DATA_EXPORT_REQUESTED, ACCOUNT_DELETION_REQUESTED,

        // Security
        SUSPICIOUS_ACTIVITY, PASSWORD_CHANGE, BRUTE_FORCE_ATTEMPT, IP_BLOCKED
    }
}
