package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    @Convert(converter = com.teleport.marketplace.security.SensitiveDataConverter.class)
    private String registrationNumber;

    @Column(nullable = false)
    @Convert(converter = com.teleport.marketplace.security.SensitiveDataConverter.class)
    private String taxVatId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompanyType companyType;

    @Enumerated(EnumType.STRING)
    private BusinessType businessType;

    // ============================================================
    // ENTERPRISE: Trade Type & Legal Verification
    // ============================================================

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TradeType tradeType = TradeType.IMPORT_EXPORT;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private LegalVerificationStatus legalVerificationStatus = LegalVerificationStatus.UNVERIFIED;

    // Trust & Risk Scoring (OECD Digital Trust)
    @Builder.Default
    private Integer trustScore = 0;

    @Builder.Default
    private Integer transactionCount = 0;

    @Builder.Default
    private Integer successfulTransactionCount = 0;

    @Builder.Default
    private Integer disputeCount = 0;

    @Column(precision = 5, scale = 2)
    @Builder.Default
    private java.math.BigDecimal onTimeDeliveryRate = java.math.BigDecimal.ZERO;

    // Company documents relationship
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<CompanyDocument> legalDocuments;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String address;

    private String website;

    @Enumerated(EnumType.STRING)
    private KybStatus kybStatus = KybStatus.PENDING;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SanctionsStatus sanctionsStatus = SanctionsStatus.PENDING;

    @Column(nullable = false, unique = true)
    private String registrationNumberHash;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<BeneficialOwner> beneficialOwners;

    public enum CompanyType {
        IMPORTER, EXPORTER, SHIPPING_COMPANY
    }

    public enum KybStatus {
        PENDING, APPROVED, REJECTED
    }

    public enum BusinessType {
        IMPORTER, EXPORTER, FREIGHT_FORWARDER, SHIPPING_COMPANY, MANUFACTURER, DISTRIBUTOR
    }

    public enum VerificationStatus {
        NOT_STARTED, PENDING, APPROVED, REJECTED, SUSPENDED
    }

    public enum SanctionsStatus {
        PENDING, CLEARED, BLOCKED, REVIEW_REQUIRED
    }

    /**
     * Trade Type - Defines what trading activities the company can perform.
     * IMPORT_ONLY: Can only import goods
     * EXPORT_ONLY: Can only export goods
     * IMPORT_EXPORT: Full trading capability
     */
    public enum TradeType {
        IMPORT_ONLY("Import Only"),
        EXPORT_ONLY("Export Only"),
        IMPORT_EXPORT("Import and Export");

        private final String displayName;

        TradeType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean canImport() {
            return this == IMPORT_ONLY || this == IMPORT_EXPORT;
        }

        public boolean canExport() {
            return this == EXPORT_ONLY || this == IMPORT_EXPORT;
        }
    }

    /**
     * Legal Verification Status - Company legal documents verification state.
     * UNVERIFIED: Mandatory documents not yet submitted/verified
     * PENDING: Documents submitted, awaiting review
     * VERIFIED: All mandatory documents verified
     * SUSPENDED: Verification suspended due to issues
     */
    public enum LegalVerificationStatus {
        UNVERIFIED("Unverified"),
        PENDING("Pending Verification"),
        VERIFIED("Verified"),
        SUSPENDED("Suspended");

        private final String displayName;

        LegalVerificationStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public BusinessType getBusinessType() {
        return businessType;
    }

    public void setBusinessType(BusinessType businessType) {
        this.businessType = businessType;
    }

    // Missing fields expected by services
    private String legalName;
    private String country;
    private String contactEmail;
    private String contactPhone;
    private String tradeLicenseUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String logo;
    private BigDecimal rating = BigDecimal.ZERO;
    private Integer reviewCount = 0;

    @ElementCollection
    private java.util.List<String> certificatesUrls;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // Stripe Connect Fields
    private String stripeAccountId;
    private boolean stripeChargesEnabled;
    private boolean stripePayoutsEnabled;
    private boolean stripeOnboardingComplete;
    private String taxId;

    // Investor-Grade Growth Fields
    private String cohort;
    private Integer profileCompleteness = 0;
    private boolean isFeatured = false;
    private LocalDateTime featuredUntil;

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

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getTaxVatId() {
        return taxVatId;
    }

    public void setTaxVatId(String taxVatId) {
        this.taxVatId = taxVatId;
    }

    public CompanyType getCompanyType() {
        return companyType;
    }

    public void setCompanyType(CompanyType companyType) {
        this.companyType = companyType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public KybStatus getKybStatus() {
        return kybStatus;
    }

    public void setKybStatus(KybStatus kybStatus) {
        this.kybStatus = kybStatus;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public SanctionsStatus getSanctionsStatus() {
        return sanctionsStatus;
    }

    public void setSanctionsStatus(SanctionsStatus sanctionsStatus) {
        this.sanctionsStatus = sanctionsStatus;
    }

    public String getRegistrationNumberHash() {
        return registrationNumberHash;
    }

    public void setRegistrationNumberHash(String registrationNumberHash) {
        this.registrationNumberHash = registrationNumberHash;
    }

    public java.util.List<BeneficialOwner> getBeneficialOwners() {
        return beneficialOwners;
    }

    public void setBeneficialOwners(java.util.List<BeneficialOwner> beneficialOwners) {
        this.beneficialOwners = beneficialOwners;
    }

    public String getLegalName() {
        return legalName != null ? legalName : companyName;
    }

    public void setLegalName(String legalName) {
        this.legalName = legalName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getTradeLicenseUrl() {
        return tradeLicenseUrl;
    }

    public void setTradeLicenseUrl(String tradeLicenseUrl) {
        this.tradeLicenseUrl = tradeLicenseUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    public java.util.List<String> getCertificatesUrls() {
        return certificatesUrls;
    }

    public void setCertificatesUrls(java.util.List<String> certificatesUrls) {
        this.certificatesUrls = certificatesUrls;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStripeAccountId() {
        return stripeAccountId;
    }

    public void setStripeAccountId(String stripeAccountId) {
        this.stripeAccountId = stripeAccountId;
    }

    public boolean isStripeChargesEnabled() {
        return stripeChargesEnabled;
    }

    public void setStripeChargesEnabled(boolean stripeChargesEnabled) {
        this.stripeChargesEnabled = stripeChargesEnabled;
    }

    public boolean isStripePayoutsEnabled() {
        return stripePayoutsEnabled;
    }

    public void setStripePayoutsEnabled(boolean stripePayoutsEnabled) {
        this.stripePayoutsEnabled = stripePayoutsEnabled;
    }

    public boolean isStripeOnboardingComplete() {
        return stripeOnboardingComplete;
    }

    public void setStripeOnboardingComplete(boolean stripeOnboardingComplete) {
        this.stripeOnboardingComplete = stripeOnboardingComplete;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    public String getCohort() {
        return cohort;
    }

    public void setCohort(String cohort) {
        this.cohort = cohort;
    }

    public Integer getProfileCompleteness() {
        return profileCompleteness;
    }

    public void setProfileCompleteness(Integer profileCompleteness) {
        this.profileCompleteness = profileCompleteness;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public LocalDateTime getFeaturedUntil() {
        return featuredUntil;
    }

    public void setFeaturedUntil(LocalDateTime featuredUntil) {
        this.featuredUntil = featuredUntil;
    }

    public boolean isVerified() {
        return verificationStatus == VerificationStatus.APPROVED;
    }

    public static CompanyBuilder builder() {
        return new CompanyBuilder();
    }

    // Compatibility methods
    public String getName() {
        return companyName;
    }

    public void setName(String name) {
        this.companyName = name;
    }

    private boolean isActive = true;

    public boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }

    public static class CompanyBuilder {

        private Company company = new Company();

        public CompanyBuilder id(Long id) {
            company.id = id;
            return this;
        }

        public CompanyBuilder user(User user) {
            company.user = user;
            return this;
        }

        public CompanyBuilder companyName(String n) {
            company.companyName = n;
            return this;
        }

        public CompanyBuilder sanctionsStatus(SanctionsStatus s) {
            company.sanctionsStatus = s;
            return this;
        }

        public Company build() {
            return company;
        }
    }
}
