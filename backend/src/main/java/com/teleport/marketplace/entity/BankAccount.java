package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Bank account entity for payment source verification.
 * Used to verify ownership and prevent fraud in payment processing.
 */
@Entity
@Table(name = "bank_accounts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "company_id")
    private Long companyId;

    // Plaid/Stripe identifiers
    @Column(name = "plaid_account_id")
    private String plaidAccountId;

    @Column(name = "stripe_bank_account_id")
    private String stripeBankAccountId;

    // Account details (masked for security)
    @Column(name = "account_name")
    private String accountName;

    @Column(name = "account_type")
    private String accountType; // checking, savings, business

    @Column(name = "institution_name")
    private String institutionName;

    @Column(name = "institution_id")
    private String institutionId;

    @Column(name = "account_mask")
    private String accountMask; // Last 4 digits only

    // Verification status
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "verification_method")
    private String verificationMethod; // PLAID_INSTANT, MICRO_DEPOSITS, MANUAL

    @Column(name = "name_match_score", precision = 5, scale = 2)
    private BigDecimal nameMatchScore; // 0-100 how well name matches user/company

    // Flags
    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "risk_flags", columnDefinition = "text[]")
    private List<String> riskFlags;

    // Audit
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private Long createdBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum VerificationStatus {
        PENDING,
        VERIFIED,
        FAILED,
        EXPIRED
    }
}
