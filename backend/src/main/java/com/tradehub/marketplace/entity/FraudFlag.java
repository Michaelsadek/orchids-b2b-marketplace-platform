package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_flags")
public class FraudFlag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    private String reasonCode;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean isResolved = false;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User u) {
        this.user = u;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity s) {
        this.severity = s;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(String r) {
        this.reasonCode = r;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String d) {
        this.description = d;
    }

    public Boolean getIsResolved() {
        return isResolved;
    }

    public void setIsResolved(Boolean r) {
        this.isResolved = r;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public static FraudFlagBuilder builder() {
        return new FraudFlagBuilder();
    }

    public static class FraudFlagBuilder {
        private FraudFlag f = new FraudFlag();

        public FraudFlagBuilder user(User u) {
            f.user = u;
            return this;
        }

        public FraudFlagBuilder severity(Severity s) {
            f.severity = s;
            return this;
        }

        public FraudFlagBuilder reasonCode(String r) {
            f.reasonCode = r;
            return this;
        }

        public FraudFlagBuilder description(String d) {
            f.description = d;
            return this;
        }

        public FraudFlagBuilder isResolved(Boolean r) {
            f.isResolved = r;
            return this;
        }

        public FraudFlag build() {
            return f;
        }
    }

    public enum Severity {
        LOW, MEDIUM, HIGH, CRITICAL
    }
}
