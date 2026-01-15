package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "company_badges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyBadge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BadgeType badgeType;

    @Column(name = "awarded_at")
    private LocalDateTime awardedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "is_active")
    private Boolean isActive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "awarded_by")
    private User awardedBy;

    private String reason;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public enum BadgeType {
        VERIFIED_EXPORTER,
        VERIFIED_IMPORTER,
        VERIFIED_SHIPPING,
        TOP_RATED_SUPPLIER,
        TRUSTED_PARTNER,
        PREMIUM_MEMBER,
        FAST_RESPONDER,
        HIGH_VOLUME_TRADER,
        COMPLIANCE_LEADER
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public BadgeType getBadgeType() {
        return badgeType;
    }

    public void setBadgeType(BadgeType badgeType) {
        this.badgeType = badgeType;
    }

    public LocalDateTime getAwardedAt() {
        return awardedAt;
    }

    public void setAwardedAt(LocalDateTime awardedAt) {
        this.awardedAt = awardedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public User getAwardedBy() {
        return awardedBy;
    }

    public void setAwardedBy(User awardedBy) {
        this.awardedBy = awardedBy;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (awardedAt == null)
            awardedAt = LocalDateTime.now();
        if (isActive == null)
            isActive = true;
    }

    public static CompanyBadgeBuilder builder() {
        return new CompanyBadgeBuilder();
    }

    public static class CompanyBadgeBuilder {
        private Long id;
        private Company company;
        private BadgeType badgeType;
        private LocalDateTime awardedAt;
        private LocalDateTime expiresAt;
        private Boolean isActive;
        private User awardedBy;
        private String reason;
        private LocalDateTime createdAt;

        public CompanyBadgeBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public CompanyBadgeBuilder company(Company company) {
            this.company = company;
            return this;
        }

        public CompanyBadgeBuilder badgeType(BadgeType badgeType) {
            this.badgeType = badgeType;
            return this;
        }

        public CompanyBadgeBuilder awardedAt(LocalDateTime awardedAt) {
            this.awardedAt = awardedAt;
            return this;
        }

        public CompanyBadgeBuilder expiresAt(LocalDateTime expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public CompanyBadgeBuilder isActive(Boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public CompanyBadgeBuilder awardedBy(User awardedBy) {
            this.awardedBy = awardedBy;
            return this;
        }

        public CompanyBadgeBuilder reason(String reason) {
            this.reason = reason;
            return this;
        }

        public CompanyBadgeBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public CompanyBadge build() {
            return new CompanyBadge(id, company, badgeType, awardedAt, expiresAt, isActive, awardedBy, reason,
                    createdAt);
        }
    }
}
