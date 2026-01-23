package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.CompanyBadge;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TrustDTO {

    public static class TrustScoreDTO {
        private Long id;
        private Long companyId;
        private String companyName;
        private BigDecimal overallScore;
        private BigDecimal transactionScore;
        private BigDecimal complianceScore;
        private BigDecimal reviewScore;
        private BigDecimal disputeScore;
        private Integer completedTransactions;
        private Integer totalTransactions;
        private Integer documentsVerified;
        private Integer totalDocuments;
        private Integer positiveReviews;
        private Integer totalReviews;
        private Integer disputesLost;
        private Integer totalDisputes;
        private Boolean adminOverride;
        private LocalDateTime lastCalculatedAt;
        private List<BadgeDTO> badges;

        public TrustScoreDTO() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Long companyId) {
            this.companyId = companyId;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }

        public BigDecimal getOverallScore() {
            return overallScore;
        }

        public void setOverallScore(BigDecimal overallScore) {
            this.overallScore = overallScore;
        }

        public BigDecimal getTransactionScore() {
            return transactionScore;
        }

        public void setTransactionScore(BigDecimal transactionScore) {
            this.transactionScore = transactionScore;
        }

        public BigDecimal getComplianceScore() {
            return complianceScore;
        }

        public void setComplianceScore(BigDecimal complianceScore) {
            this.complianceScore = complianceScore;
        }

        public BigDecimal getReviewScore() {
            return reviewScore;
        }

        public void setReviewScore(BigDecimal reviewScore) {
            this.reviewScore = reviewScore;
        }

        public BigDecimal getDisputeScore() {
            return disputeScore;
        }

        public void setDisputeScore(BigDecimal disputeScore) {
            this.disputeScore = disputeScore;
        }

        public Integer getCompletedTransactions() {
            return completedTransactions;
        }

        public void setCompletedTransactions(Integer completedTransactions) {
            this.completedTransactions = completedTransactions;
        }

        public Integer getTotalTransactions() {
            return totalTransactions;
        }

        public void setTotalTransactions(Integer totalTransactions) {
            this.totalTransactions = totalTransactions;
        }

        public Integer getDocumentsVerified() {
            return documentsVerified;
        }

        public void setDocumentsVerified(Integer documentsVerified) {
            this.documentsVerified = documentsVerified;
        }

        public Integer getTotalDocuments() {
            return totalDocuments;
        }

        public void setTotalDocuments(Integer totalDocuments) {
            this.totalDocuments = totalDocuments;
        }

        public Integer getPositiveReviews() {
            return positiveReviews;
        }

        public void setPositiveReviews(Integer positiveReviews) {
            this.positiveReviews = positiveReviews;
        }

        public Integer getTotalReviews() {
            return totalReviews;
        }

        public void setTotalReviews(Integer totalReviews) {
            this.totalReviews = totalReviews;
        }

        public Integer getDisputesLost() {
            return disputesLost;
        }

        public void setDisputesLost(Integer disputesLost) {
            this.disputesLost = disputesLost;
        }

        public Integer getTotalDisputes() {
            return totalDisputes;
        }

        public void setTotalDisputes(Integer totalDisputes) {
            this.totalDisputes = totalDisputes;
        }

        public Boolean getAdminOverride() {
            return adminOverride;
        }

        public void setAdminOverride(Boolean adminOverride) {
            this.adminOverride = adminOverride;
        }

        public LocalDateTime getLastCalculatedAt() {
            return lastCalculatedAt;
        }

        public void setLastCalculatedAt(LocalDateTime lastCalculatedAt) {
            this.lastCalculatedAt = lastCalculatedAt;
        }

        public List<BadgeDTO> getBadges() {
            return badges;
        }

        public void setBadges(List<BadgeDTO> badges) {
            this.badges = badges;
        }

        public static TrustScoreDTOBuilder builder() {
            return new TrustScoreDTOBuilder();
        }

        public static class TrustScoreDTOBuilder {
            private TrustScoreDTO dto = new TrustScoreDTO();

            public TrustScoreDTOBuilder id(Long id) {
                dto.id = id;
                return this;
            }

            public TrustScoreDTOBuilder companyId(Long id) {
                dto.companyId = id;
                return this;
            }

            public TrustScoreDTOBuilder companyName(String name) {
                dto.companyName = name;
                return this;
            }

            public TrustScoreDTOBuilder overallScore(BigDecimal s) {
                dto.overallScore = s;
                return this;
            }

            public TrustScoreDTOBuilder transactionScore(BigDecimal s) {
                dto.transactionScore = s;
                return this;
            }

            public TrustScoreDTOBuilder complianceScore(BigDecimal s) {
                dto.complianceScore = s;
                return this;
            }

            public TrustScoreDTOBuilder reviewScore(BigDecimal s) {
                dto.reviewScore = s;
                return this;
            }

            public TrustScoreDTOBuilder disputeScore(BigDecimal s) {
                dto.disputeScore = s;
                return this;
            }

            public TrustScoreDTOBuilder completedTransactions(Integer c) {
                dto.completedTransactions = c;
                return this;
            }

            public TrustScoreDTOBuilder totalTransactions(Integer c) {
                dto.totalTransactions = c;
                return this;
            }

            public TrustScoreDTOBuilder documentsVerified(Integer c) {
                dto.documentsVerified = c;
                return this;
            }

            public TrustScoreDTOBuilder totalDocuments(Integer c) {
                dto.totalDocuments = c;
                return this;
            }

            public TrustScoreDTOBuilder positiveReviews(Integer c) {
                dto.positiveReviews = c;
                return this;
            }

            public TrustScoreDTOBuilder totalReviews(Integer c) {
                dto.totalReviews = c;
                return this;
            }

            public TrustScoreDTOBuilder disputesLost(Integer c) {
                dto.disputesLost = c;
                return this;
            }

            public TrustScoreDTOBuilder totalDisputes(Integer c) {
                dto.totalDisputes = c;
                return this;
            }

            public TrustScoreDTOBuilder adminOverride(Boolean b) {
                dto.adminOverride = b;
                return this;
            }

            public TrustScoreDTOBuilder lastCalculatedAt(LocalDateTime t) {
                dto.lastCalculatedAt = t;
                return this;
            }

            public TrustScoreDTOBuilder badges(List<BadgeDTO> b) {
                dto.badges = b;
                return this;
            }

            public TrustScoreDTO build() {
                return dto;
            }
        }
    }

    public static class BadgeDTO {
        private Long id;
        private Long companyId;
        private CompanyBadge.BadgeType badgeType;
        private String badgeName;
        private String badgeDescription;
        private LocalDateTime awardedAt;
        private LocalDateTime expiresAt;
        private Boolean isActive;
        private String reason;

        public BadgeDTO() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Long companyId) {
            this.companyId = companyId;
        }

        public CompanyBadge.BadgeType getBadgeType() {
            return badgeType;
        }

        public void setBadgeType(CompanyBadge.BadgeType badgeType) {
            this.badgeType = badgeType;
        }

        public String getBadgeName() {
            return badgeName;
        }

        public void setBadgeName(String badgeName) {
            this.badgeName = badgeName;
        }

        public String getBadgeDescription() {
            return badgeDescription;
        }

        public void setBadgeDescription(String badgeDescription) {
            this.badgeDescription = badgeDescription;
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

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public static BadgeDTOBuilder builder() {
            return new BadgeDTOBuilder();
        }

        public static class BadgeDTOBuilder {
            private BadgeDTO dto = new BadgeDTO();

            public BadgeDTOBuilder id(Long id) {
                dto.id = id;
                return this;
            }

            public BadgeDTOBuilder companyId(Long id) {
                dto.companyId = id;
                return this;
            }

            public BadgeDTOBuilder badgeType(CompanyBadge.BadgeType t) {
                dto.badgeType = t;
                return this;
            }

            public BadgeDTOBuilder badgeName(String s) {
                dto.badgeName = s;
                return this;
            }

            public BadgeDTOBuilder badgeDescription(String s) {
                dto.badgeDescription = s;
                return this;
            }

            public BadgeDTOBuilder awardedAt(LocalDateTime t) {
                dto.awardedAt = t;
                return this;
            }

            public BadgeDTOBuilder expiresAt(LocalDateTime t) {
                dto.expiresAt = t;
                return this;
            }

            public BadgeDTOBuilder isActive(Boolean b) {
                dto.isActive = b;
                return this;
            }

            public BadgeDTOBuilder reason(String s) {
                dto.reason = s;
                return this;
            }

            public BadgeDTO build() {
                return dto;
            }
        }
    }

    public static class AwardBadgeRequest {
        @NotNull(message = "Company ID is required")
        private Long companyId;
        @NotNull(message = "Badge type is required")
        private CompanyBadge.BadgeType badgeType;
        private String reason;
        private LocalDateTime expiresAt;

        public Long getCompanyId() {
            return companyId;
        }

        public CompanyBadge.BadgeType getBadgeType() {
            return badgeType;
        }

        public String getReason() {
            return reason;
        }

        public LocalDateTime getExpiresAt() {
            return expiresAt;
        }

        public void setCompanyId(Long companyId) {
            this.companyId = companyId;
        }

        public void setBadgeType(CompanyBadge.BadgeType badgeType) {
            this.badgeType = badgeType;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public void setExpiresAt(LocalDateTime expiresAt) {
            this.expiresAt = expiresAt;
        }
    }

    public static class AdminOverrideRequest {
        @NotNull(message = "Company ID is required")
        private Long companyId;
        @NotNull(message = "Override score is required")
        private BigDecimal overrideScore;
        private String reason;

        public Long getCompanyId() {
            return companyId;
        }

        public BigDecimal getOverrideScore() {
            return overrideScore;
        }

        public String getReason() {
            return reason;
        }

        public void setCompanyId(Long companyId) {
            this.companyId = companyId;
        }

        public void setOverrideScore(BigDecimal overrideScore) {
            this.overrideScore = overrideScore;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    public static class TrustScoreSummary {
        private Long companyId;
        private String companyName;
        private BigDecimal overallScore;
        private String scoreLevel;
        private Integer badgeCount;
        private Boolean isVerified;
        private List<String> topBadges;

        public TrustScoreSummary() {
        }

        public Long getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Long companyId) {
            this.companyId = companyId;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }

        public BigDecimal getOverallScore() {
            return overallScore;
        }

        public void setOverallScore(BigDecimal overallScore) {
            this.overallScore = overallScore;
        }

        public String getScoreLevel() {
            return scoreLevel;
        }

        public void setScoreLevel(String scoreLevel) {
            this.scoreLevel = scoreLevel;
        }

        public Integer getBadgeCount() {
            return badgeCount;
        }

        public void setBadgeCount(Integer badgeCount) {
            this.badgeCount = badgeCount;
        }

        public Boolean getIsVerified() {
            return isVerified;
        }

        public void setIsVerified(Boolean isVerified) {
            this.isVerified = isVerified;
        }

        public List<String> getTopBadges() {
            return topBadges;
        }

        public void setTopBadges(List<String> topBadges) {
            this.topBadges = topBadges;
        }

        public static TrustScoreSummaryBuilder builder() {
            return new TrustScoreSummaryBuilder();
        }

        public static class TrustScoreSummaryBuilder {
            private TrustScoreSummary dto = new TrustScoreSummary();

            public TrustScoreSummaryBuilder companyId(Long id) {
                dto.companyId = id;
                return this;
            }

            public TrustScoreSummaryBuilder companyName(String s) {
                dto.companyName = s;
                return this;
            }

            public TrustScoreSummaryBuilder overallScore(BigDecimal s) {
                dto.overallScore = s;
                return this;
            }

            public TrustScoreSummaryBuilder scoreLevel(String s) {
                dto.scoreLevel = s;
                return this;
            }

            public TrustScoreSummaryBuilder badgeCount(Integer c) {
                dto.badgeCount = c;
                return this;
            }

            public TrustScoreSummaryBuilder isVerified(Boolean b) {
                dto.isVerified = b;
                return this;
            }

            public TrustScoreSummaryBuilder topBadges(List<String> l) {
                dto.topBadges = l;
                return this;
            }

            public TrustScoreSummary build() {
                return dto;
            }
        }
    }
}
