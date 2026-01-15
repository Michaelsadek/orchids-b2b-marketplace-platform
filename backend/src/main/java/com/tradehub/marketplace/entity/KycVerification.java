package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kyc_verifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KycVerification extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private VerificationStatus status = VerificationStatus.PENDING;

    @Column(name = "government_id_type")
    private String governmentIdType;

    @Column(name = "government_id_number_hash")
    private String governmentIdNumberHash;

    @Column(name = "government_id_country")
    private String governmentIdCountry;

    @Column(name = "government_id_expiry")
    private LocalDate governmentIdExpiry;

    @Column(name = "government_id_url", length = 500)
    private String governmentIdUrl;

    @Column(name = "selfie_url", length = 500)
    private String selfieUrl;

    @Column(name = "selfie_verified")
    @Builder.Default
    private Boolean selfieVerified = false;

    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    private String city;
    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    private String country;

    @Column(name = "address_proof_type")
    private String addressProofType;

    @Column(name = "address_proof_url", length = 500)
    private String addressProofUrl;

    @Column(name = "bank_account_holder")
    private String bankAccountHolder;

    @Column(name = "bank_account_number_hash")
    private String bankAccountNumberHash;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "bank_country")
    private String bankCountry;

    @Column(name = "bank_proof_url", length = 500)
    private String bankProofUrl;

    @Column(name = "trade_intent_declaration", columnDefinition = "TEXT")
    private String tradeIntentDeclaration;

    @Column(name = "trade_intent_categories", columnDefinition = "TEXT")
    private String tradeIntentCategories;

    @Column(name = "estimated_monthly_volume")
    private String estimatedMonthlyVolume;

    @Column(name = "source_of_funds")
    private String sourceOfFunds;

    @Column(name = "risk_score")
    @Builder.Default
    private Integer riskScore = 0;

    @Column(name = "risk_factors", columnDefinition = "TEXT")
    private String riskFactors;

    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "expires_at")
    private LocalDate expiresAt;
}
