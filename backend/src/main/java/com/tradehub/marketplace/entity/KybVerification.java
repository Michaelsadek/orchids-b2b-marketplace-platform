package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kyb_verifications")
public class KybVerification extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false, unique = true)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus status = VerificationStatus.PENDING;

    @Column(name = "business_registration_number")
    private String businessRegistrationNumber;

    @Column(name = "business_registration_number_hash")
    private String businessRegistrationNumberHash;

    @Column(name = "business_registration_country")
    private String businessRegistrationCountry;

    @Column(name = "business_registration_date")
    private LocalDate businessRegistrationDate;

    @Column(name = "business_registration_url", length = 500)
    private String businessRegistrationUrl;

    @Column(name = "tax_certificate_number")
    private String taxCertificateNumber;

    @Column(name = "tax_certificate_number_hash")
    private String taxCertificateNumberHash;

    @Column(name = "tax_certificate_url", length = 500)
    private String taxCertificateUrl;

    @Column(name = "vat_number")
    private String vatNumber;

    @Column(name = "vat_certificate_url", length = 500)
    private String vatCertificateUrl;

    @Column(name = "import_export_license_number")
    private String importExportLicenseNumber;

    @Column(name = "import_export_license_url", length = 500)
    private String importExportLicenseUrl;

    @Column(name = "import_export_license_expiry")
    private LocalDate importExportLicenseExpiry;

    @Column(name = "company_address_line1")
    private String companyAddressLine1;

    @Column(name = "company_address_line2")
    private String companyAddressLine2;

    @Column(name = "company_city")
    private String companyCity;

    @Column(name = "company_state")
    private String companyState;

    @Column(name = "company_postal_code")
    private String companyPostalCode;

    @Column(name = "company_country")
    private String companyCountry;

    @Column(name = "address_proof_type")
    private String addressProofType;

    @Column(name = "address_proof_url", length = 500)
    private String addressProofUrl;

    @Column(name = "signatory_name")
    private String signatoryName;

    @Column(name = "signatory_title")
    private String signatoryTitle;

    @Column(name = "signatory_id_type")
    private String signatoryIdType;

    @Column(name = "signatory_id_number_hash")
    private String signatoryIdNumberHash;

    @Column(name = "signatory_id_url", length = 500)
    private String signatoryIdUrl;

    @Column(name = "signatory_authorization_url", length = 500)
    private String signatoryAuthorizationUrl;

    @Column(name = "beneficial_owners_declared")
    private Boolean beneficialOwnersDeclared = false;

    @Column(name = "beneficial_owners_data", columnDefinition = "TEXT")
    private String beneficialOwnersData;

    @Column(name = "annual_revenue_range")
    private String annualRevenueRange;

    @Column(name = "employee_count_range")
    private String employeeCountRange;

    @Column(name = "years_in_business")
    private Integer yearsInBusiness;

    @Column(name = "primary_trade_categories", columnDefinition = "TEXT")
    private String primaryTradeCategories;

    @Column(name = "primary_trade_countries", columnDefinition = "TEXT")
    private String primaryTradeCountries;

    @Column(name = "bank_account_holder")
    private String bankAccountHolder;

    @Column(name = "bank_account_number_hash")
    private String bankAccountNumberHash;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "bank_country")
    private String bankCountry;

    @Column(name = "bank_statement_url", length = 500)
    private String bankStatementUrl;

    @Column(name = "risk_score")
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

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company c) {
        this.company = c;
    }

    public VerificationStatus getStatus() {
        return status;
    }

    public void setStatus(VerificationStatus s) {
        this.status = s;
    }

    public String getBusinessRegistrationNumber() {
        return businessRegistrationNumber;
    }

    public void setBusinessRegistrationNumber(String n) {
        this.businessRegistrationNumber = n;
    }

    public String getBusinessRegistrationNumberHash() {
        return businessRegistrationNumberHash;
    }

    public void setBusinessRegistrationNumberHash(String h) {
        this.businessRegistrationNumberHash = h;
    }

    public String getBusinessRegistrationCountry() {
        return businessRegistrationCountry;
    }

    public void setBusinessRegistrationCountry(String c) {
        this.businessRegistrationCountry = c;
    }

    public LocalDate getBusinessRegistrationDate() {
        return businessRegistrationDate;
    }

    public void setBusinessRegistrationDate(LocalDate d) {
        this.businessRegistrationDate = d;
    }

    public String getBusinessRegistrationUrl() {
        return businessRegistrationUrl;
    }

    public void setBusinessRegistrationUrl(String u) {
        this.businessRegistrationUrl = u;
    }

    public String getTaxCertificateNumber() {
        return taxCertificateNumber;
    }

    public void setTaxCertificateNumber(String n) {
        this.taxCertificateNumber = n;
    }

    public String getTaxCertificateNumberHash() {
        return taxCertificateNumberHash;
    }

    public void setTaxCertificateNumberHash(String h) {
        this.taxCertificateNumberHash = h;
    }

    public String getTaxCertificateUrl() {
        return taxCertificateUrl;
    }

    public void setTaxCertificateUrl(String u) {
        this.taxCertificateUrl = u;
    }

    public String getVatNumber() {
        return vatNumber;
    }

    public void setVatNumber(String n) {
        this.vatNumber = n;
    }

    public String getVatCertificateUrl() {
        return vatCertificateUrl;
    }

    public void setVatCertificateUrl(String u) {
        this.vatCertificateUrl = u;
    }

    public String getImportExportLicenseNumber() {
        return importExportLicenseNumber;
    }

    public void setImportExportLicenseNumber(String n) {
        this.importExportLicenseNumber = n;
    }

    public String getImportExportLicenseUrl() {
        return importExportLicenseUrl;
    }

    public void setImportExportLicenseUrl(String u) {
        this.importExportLicenseUrl = u;
    }

    public LocalDate getImportExportLicenseExpiry() {
        return importExportLicenseExpiry;
    }

    public void setImportExportLicenseExpiry(LocalDate d) {
        this.importExportLicenseExpiry = d;
    }

    public String getCompanyAddressLine1() {
        return companyAddressLine1;
    }

    public void setCompanyAddressLine1(String a) {
        this.companyAddressLine1 = a;
    }

    public String getCompanyAddressLine2() {
        return companyAddressLine2;
    }

    public void setCompanyAddressLine2(String a) {
        this.companyAddressLine2 = a;
    }

    public String getCompanyCity() {
        return companyCity;
    }

    public void setCompanyCity(String c) {
        this.companyCity = c;
    }

    public String getCompanyState() {
        return companyState;
    }

    public void setCompanyState(String s) {
        this.companyState = s;
    }

    public String getCompanyPostalCode() {
        return companyPostalCode;
    }

    public void setCompanyPostalCode(String p) {
        this.companyPostalCode = p;
    }

    public String getCompanyCountry() {
        return companyCountry;
    }

    public void setCompanyCountry(String c) {
        this.companyCountry = c;
    }

    public String getAddressProofType() {
        return addressProofType;
    }

    public void setAddressProofType(String t) {
        this.addressProofType = t;
    }

    public String getAddressProofUrl() {
        return addressProofUrl;
    }

    public void setAddressProofUrl(String u) {
        this.addressProofUrl = u;
    }

    public String getSignatoryName() {
        return signatoryName;
    }

    public void setSignatoryName(String n) {
        this.signatoryName = n;
    }

    public String getSignatoryTitle() {
        return signatoryTitle;
    }

    public void setSignatoryTitle(String t) {
        this.signatoryTitle = t;
    }

    public String getSignatoryIdType() {
        return signatoryIdType;
    }

    public void setSignatoryIdType(String t) {
        this.signatoryIdType = t;
    }

    public String getSignatoryIdNumberHash() {
        return signatoryIdNumberHash;
    }

    public void setSignatoryIdNumberHash(String h) {
        this.signatoryIdNumberHash = h;
    }

    public String getSignatoryIdUrl() {
        return signatoryIdUrl;
    }

    public void setSignatoryIdUrl(String u) {
        this.signatoryIdUrl = u;
    }

    public String getSignatoryAuthorizationUrl() {
        return signatoryAuthorizationUrl;
    }

    public void setSignatoryAuthorizationUrl(String u) {
        this.signatoryAuthorizationUrl = u;
    }

    public Boolean getBeneficialOwnersDeclared() {
        return beneficialOwnersDeclared;
    }

    public void setBeneficialOwnersDeclared(Boolean b) {
        this.beneficialOwnersDeclared = b;
    }

    public String getBeneficialOwnersData() {
        return beneficialOwnersData;
    }

    public void setBeneficialOwnersData(String d) {
        this.beneficialOwnersData = d;
    }

    public String getAnnualRevenueRange() {
        return annualRevenueRange;
    }

    public void setAnnualRevenueRange(String r) {
        this.annualRevenueRange = r;
    }

    public String getEmployeeCountRange() {
        return employeeCountRange;
    }

    public void setEmployeeCountRange(String r) {
        this.employeeCountRange = r;
    }

    public Integer getYearsInBusiness() {
        return yearsInBusiness;
    }

    public void setYearsInBusiness(Integer y) {
        this.yearsInBusiness = y;
    }

    public String getPrimaryTradeCategories() {
        return primaryTradeCategories;
    }

    public void setPrimaryTradeCategories(String c) {
        this.primaryTradeCategories = c;
    }

    public String getPrimaryTradeCountries() {
        return primaryTradeCountries;
    }

    public void setPrimaryTradeCountries(String c) {
        this.primaryTradeCountries = c;
    }

    public String getBankAccountHolder() {
        return bankAccountHolder;
    }

    public void setBankAccountHolder(String h) {
        this.bankAccountHolder = h;
    }

    public String getBankAccountNumberHash() {
        return bankAccountNumberHash;
    }

    public void setBankAccountNumberHash(String h) {
        this.bankAccountNumberHash = h;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String n) {
        this.bankName = n;
    }

    public String getBankCountry() {
        return bankCountry;
    }

    public void setBankCountry(String c) {
        this.bankCountry = c;
    }

    public String getBankStatementUrl() {
        return bankStatementUrl;
    }

    public void setBankStatementUrl(String u) {
        this.bankStatementUrl = u;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Integer s) {
        this.riskScore = s;
    }

    public String getRiskFactors() {
        return riskFactors;
    }

    public void setRiskFactors(String f) {
        this.riskFactors = f;
    }

    public String getVerificationNotes() {
        return verificationNotes;
    }

    public void setVerificationNotes(String n) {
        this.verificationNotes = n;
    }

    public User getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(User u) {
        this.reviewedBy = u;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime t) {
        this.reviewedAt = t;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime t) {
        this.submittedAt = t;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDate d) {
        this.expiresAt = d;
    }

    public static KybVerificationBuilder builder() {
        return new KybVerificationBuilder();
    }

    public static class KybVerificationBuilder {
        private KybVerification v = new KybVerification();

        public KybVerificationBuilder company(Company c) {
            v.company = c;
            return this;
        }

        public KybVerificationBuilder status(VerificationStatus s) {
            v.status = s;
            return this;
        }

        public KybVerificationBuilder riskScore(Integer s) {
            v.riskScore = s;
            return this;
        }

        public KybVerification build() {
            return v;
        }
    }
}
