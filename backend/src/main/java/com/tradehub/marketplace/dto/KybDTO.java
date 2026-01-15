package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.VerificationStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class KybDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KybSubmissionRequest {
        private String businessRegistrationNumber;
        private String businessRegistrationCountry;
        private LocalDate businessRegistrationDate;
        private String taxCertificateNumber;
        private String vatNumber;
        private String importExportLicenseNumber;
        private LocalDate importExportLicenseExpiry;
        private String companyAddressLine1;
        private String companyAddressLine2;
        private String companyCity;
        private String companyState;
        private String companyPostalCode;
        private String companyCountry;
        private String addressProofType;
        private String signatoryName;
        private String signatoryTitle;
        private String signatoryIdType;
        private String signatoryIdNumber;
        private Boolean beneficialOwnersDeclared;
        private String beneficialOwnersData;
        private String annualRevenueRange;
        private String employeeCountRange;
        private Integer yearsInBusiness;
        private String primaryTradeCategories;
        private String primaryTradeCountries;
        private String bankAccountHolder;
        private String bankAccountNumber;
        private String bankName;
        private String bankCountry;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KybResponse {
        private Long id;
        private Long companyId;
        private String companyName;
        private VerificationStatus status;
        private String businessRegistrationCountry;
        private LocalDate businessRegistrationDate;
        private boolean businessRegistrationUploaded;
        private boolean taxCertificateUploaded;
        private boolean vatCertificateUploaded;
        private boolean importExportLicenseUploaded;
        private LocalDate importExportLicenseExpiry;
        private String companyAddressLine1;
        private String companyCity;
        private String companyState;
        private String companyPostalCode;
        private String companyCountry;
        private boolean addressProofUploaded;
        private String signatoryName;
        private String signatoryTitle;
        private boolean signatoryIdUploaded;
        private boolean signatoryAuthorizationUploaded;
        private Boolean beneficialOwnersDeclared;
        private String annualRevenueRange;
        private String employeeCountRange;
        private Integer yearsInBusiness;
        private String bankName;
        private String bankCountry;
        private boolean bankStatementUploaded;
        private Integer riskScore;
        private String riskLevel;
        private LocalDateTime submittedAt;
        private LocalDateTime reviewedAt;
        private String verificationNotes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KybReviewRequest {
        private VerificationStatus decision;
        private String verificationNotes;
        private String rejectionReason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KybStatusResponse {
        private VerificationStatus status;
        private boolean canTrade;
        private boolean canMessage;
        private boolean canTransact;
        private String message;
        private Integer completionPercentage;
        private List<String> pendingSteps;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BeneficialOwner {
        private String name;
        private String nationality;
        private Double ownershipPercentage;
        private String idType;
        private String idNumber;
    }
}
