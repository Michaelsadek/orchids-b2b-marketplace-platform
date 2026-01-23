package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trust_scores")
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrustScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false, unique = true)
    private Company company;

    @Column(precision = 5, scale = 2)
    private BigDecimal overallScore;

    @Column(precision = 5, scale = 2)
    private BigDecimal transactionScore;

    @Column(precision = 5, scale = 2)
    private BigDecimal complianceScore;

    @Column(precision = 5, scale = 2)
    private BigDecimal reviewScore;

    @Column(precision = 5, scale = 2)
    private BigDecimal disputeScore;

    private Integer completedTransactions;

    private Integer totalTransactions;

    private Integer documentsVerified;

    private Integer totalDocuments;

    private Integer positiveReviews;

    private Integer totalReviews;

    private Integer disputesLost;

    private Integer totalDisputes;

    @Column(name = "admin_override")
    private Boolean adminOverride;

    @Column(name = "admin_override_score", precision = 5, scale = 2)
    private BigDecimal adminOverrideScore;

    @Column(name = "admin_override_reason")
    private String adminOverrideReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_override_by")
    private User adminOverrideBy;

    @Column(name = "last_calculated_at")
    private LocalDateTime lastCalculatedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (adminOverride == null)
            adminOverride = false;
        if (completedTransactions == null)
            completedTransactions = 0;
        if (totalTransactions == null)
            totalTransactions = 0;
        if (documentsVerified == null)
            documentsVerified = 0;
        if (totalDocuments == null)
            totalDocuments = 0;
        if (positiveReviews == null)
            positiveReviews = 0;
        if (totalReviews == null)
            totalReviews = 0;
        if (disputesLost == null)
            disputesLost = 0;
        if (totalDisputes == null)
            totalDisputes = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getCompletedTransactions() {
        return completedTransactions;
    }

    public Integer getTotalTransactions() {
        return totalTransactions;
    }

    public Integer getDocumentsVerified() {
        return documentsVerified;
    }

    public Integer getTotalDocuments() {
        return totalDocuments;
    }

    public Integer getPositiveReviews() {
        return positiveReviews;
    }

    public Integer getTotalReviews() {
        return totalReviews;
    }

    public Integer getDisputesLost() {
        return disputesLost;
    }

    public Integer getTotalDisputes() {
        return totalDisputes;
    }

    public Company getCompany() {
        return company;
    }

    public BigDecimal getOverallScore() {
        return overallScore;
    }

    public BigDecimal getTransactionScore() {
        return transactionScore;
    }

    public BigDecimal getComplianceScore() {
        return complianceScore;
    }

    public BigDecimal getReviewScore() {
        return reviewScore;
    }

    public BigDecimal getDisputeScore() {
        return disputeScore;
    }

    public Boolean getAdminOverride() {
        return adminOverride;
    }

    public BigDecimal getAdminOverrideScore() {
        return adminOverrideScore;
    }

    public LocalDateTime getLastCalculatedAt() {
        return lastCalculatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setAdminOverride(Boolean adminOverride) {
        this.adminOverride = adminOverride;
    }

    public void setAdminOverrideScore(BigDecimal adminOverrideScore) {
        this.adminOverrideScore = adminOverrideScore;
    }

    public void setAdminOverrideReason(String adminOverrideReason) {
        this.adminOverrideReason = adminOverrideReason;
    }

    public void setAdminOverrideBy(User adminOverrideBy) {
        this.adminOverrideBy = adminOverrideBy;
    }

    public void setOverallScore(BigDecimal overallScore) {
        this.overallScore = overallScore;
    }

    public void setTransactionScore(BigDecimal transactionScore) {
        this.transactionScore = transactionScore;
    }

    public void setComplianceScore(BigDecimal complianceScore) {
        this.complianceScore = complianceScore;
    }

    public void setReviewScore(BigDecimal reviewScore) {
        this.reviewScore = reviewScore;
    }

    public void setDisputeScore(BigDecimal disputeScore) {
        this.disputeScore = disputeScore;
    }

    public void setCompletedTransactions(Integer completedTransactions) {
        this.completedTransactions = completedTransactions;
    }

    public void setTotalTransactions(Integer totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public void setDocumentsVerified(Integer documentsVerified) {
        this.documentsVerified = documentsVerified;
    }

    public void setTotalDocuments(Integer totalDocuments) {
        this.totalDocuments = totalDocuments;
    }

    public void setPositiveReviews(Integer positiveReviews) {
        this.positiveReviews = positiveReviews;
    }

    public void setTotalReviews(Integer totalReviews) {
        this.totalReviews = totalReviews;
    }

    public void setDisputesLost(Integer disputesLost) {
        this.disputesLost = disputesLost;
    }

    public void setTotalDisputes(Integer totalDisputes) {
        this.totalDisputes = totalDisputes;
    }

    public void setLastCalculatedAt(LocalDateTime lastCalculatedAt) {
        this.lastCalculatedAt = lastCalculatedAt;
    }
}
