package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.VerificationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class KycDTO {
    public static class KycSubmissionRequest {
        private String governmentIdType;
        private String governmentIdNumber;
        private String governmentIdCountry;
        private LocalDate governmentIdExpiry;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private String addressProofType;
        private String bankAccountHolder;
        private String bankAccountNumber;
        private String bankName;
        private String bankCountry;
        private String tradeIntentDeclaration;
        private String tradeIntentCategories;
        private String estimatedMonthlyVolume;
        private String sourceOfFunds;

        public String getGovernmentIdType() {
            return governmentIdType;
        }

        public void setGovernmentIdType(String governmentIdType) {
            this.governmentIdType = governmentIdType;
        }

        public String getGovernmentIdNumber() {
            return governmentIdNumber;
        }

        public void setGovernmentIdNumber(String governmentIdNumber) {
            this.governmentIdNumber = governmentIdNumber;
        }

        public String getGovernmentIdCountry() {
            return governmentIdCountry;
        }

        public void setGovernmentIdCountry(String governmentIdCountry) {
            this.governmentIdCountry = governmentIdCountry;
        }

        public LocalDate getGovernmentIdExpiry() {
            return governmentIdExpiry;
        }

        public void setGovernmentIdExpiry(LocalDate governmentIdExpiry) {
            this.governmentIdExpiry = governmentIdExpiry;
        }

        public String getAddressLine1() {
            return addressLine1;
        }

        public void setAddressLine1(String addressLine1) {
            this.addressLine1 = addressLine1;
        }

        public String getAddressLine2() {
            return addressLine2;
        }

        public void setAddressLine2(String addressLine2) {
            this.addressLine2 = addressLine2;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getPostalCode() {
            return postalCode;
        }

        public void setPostalCode(String postalCode) {
            this.postalCode = postalCode;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getAddressProofType() {
            return addressProofType;
        }

        public void setAddressProofType(String addressProofType) {
            this.addressProofType = addressProofType;
        }

        public String getBankAccountHolder() {
            return bankAccountHolder;
        }

        public void setBankAccountHolder(String bankAccountHolder) {
            this.bankAccountHolder = bankAccountHolder;
        }

        public String getBankAccountNumber() {
            return bankAccountNumber;
        }

        public void setBankAccountNumber(String bankAccountNumber) {
            this.bankAccountNumber = bankAccountNumber;
        }

        public String getBankName() {
            return bankName;
        }

        public void setBankName(String bankName) {
            this.bankName = bankName;
        }

        public String getBankCountry() {
            return bankCountry;
        }

        public void setBankCountry(String bankCountry) {
            this.bankCountry = bankCountry;
        }

        public String getTradeIntentDeclaration() {
            return tradeIntentDeclaration;
        }

        public void setTradeIntentDeclaration(String tradeIntentDeclaration) {
            this.tradeIntentDeclaration = tradeIntentDeclaration;
        }

        public String getTradeIntentCategories() {
            return tradeIntentCategories;
        }

        public void setTradeIntentCategories(String tradeIntentCategories) {
            this.tradeIntentCategories = tradeIntentCategories;
        }

        public String getEstimatedMonthlyVolume() {
            return estimatedMonthlyVolume;
        }

        public void setEstimatedMonthlyVolume(String estimatedMonthlyVolume) {
            this.estimatedMonthlyVolume = estimatedMonthlyVolume;
        }

        public String getSourceOfFunds() {
            return sourceOfFunds;
        }

        public void setSourceOfFunds(String sourceOfFunds) {
            this.sourceOfFunds = sourceOfFunds;
        }
    }

    public static class KycResponse {
        private Long id;
        private Long userId;
        private VerificationStatus status;
        private String governmentIdType;
        private String governmentIdCountry;
        private LocalDate governmentIdExpiry;
        private boolean governmentIdUploaded;
        private boolean selfieUploaded;
        private boolean selfieVerified;
        private String addressLine1;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private boolean addressProofUploaded;
        private String bankName;
        private String bankCountry;
        private boolean bankProofUploaded;
        private String tradeIntentDeclaration;
        private String estimatedMonthlyVolume;
        private Integer riskScore;
        private String riskLevel;
        private LocalDateTime submittedAt;
        private LocalDateTime reviewedAt;
        private String verificationNotes;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public VerificationStatus getStatus() {
            return status;
        }

        public void setStatus(VerificationStatus status) {
            this.status = status;
        }

        public String getGovernmentIdType() {
            return governmentIdType;
        }

        public void setGovernmentIdType(String governmentIdType) {
            this.governmentIdType = governmentIdType;
        }

        public String getGovernmentIdCountry() {
            return governmentIdCountry;
        }

        public void setGovernmentIdCountry(String governmentIdCountry) {
            this.governmentIdCountry = governmentIdCountry;
        }

        public LocalDate getGovernmentIdExpiry() {
            return governmentIdExpiry;
        }

        public void setGovernmentIdExpiry(LocalDate governmentIdExpiry) {
            this.governmentIdExpiry = governmentIdExpiry;
        }

        public boolean isGovernmentIdUploaded() {
            return governmentIdUploaded;
        }

        public void setGovernmentIdUploaded(boolean governmentIdUploaded) {
            this.governmentIdUploaded = governmentIdUploaded;
        }

        public boolean isSelfieUploaded() {
            return selfieUploaded;
        }

        public void setSelfieUploaded(boolean selfieUploaded) {
            this.selfieUploaded = selfieUploaded;
        }

        public boolean isSelfieVerified() {
            return selfieVerified;
        }

        public void setSelfieVerified(boolean selfieVerified) {
            this.selfieVerified = selfieVerified;
        }

        public String getAddressLine1() {
            return addressLine1;
        }

        public void setAddressLine1(String addressLine1) {
            this.addressLine1 = addressLine1;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getPostalCode() {
            return postalCode;
        }

        public void setPostalCode(String postalCode) {
            this.postalCode = postalCode;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public boolean isAddressProofUploaded() {
            return addressProofUploaded;
        }

        public void setAddressProofUploaded(boolean addressProofUploaded) {
            this.addressProofUploaded = addressProofUploaded;
        }

        public String getBankName() {
            return bankName;
        }

        public void setBankName(String bankName) {
            this.bankName = bankName;
        }

        public String getBankCountry() {
            return bankCountry;
        }

        public void setBankCountry(String bankCountry) {
            this.bankCountry = bankCountry;
        }

        public boolean isBankProofUploaded() {
            return bankProofUploaded;
        }

        public void setBankProofUploaded(boolean bankProofUploaded) {
            this.bankProofUploaded = bankProofUploaded;
        }

        public String getTradeIntentDeclaration() {
            return tradeIntentDeclaration;
        }

        public void setTradeIntentDeclaration(String tradeIntentDeclaration) {
            this.tradeIntentDeclaration = tradeIntentDeclaration;
        }

        public String getEstimatedMonthlyVolume() {
            return estimatedMonthlyVolume;
        }

        public void setEstimatedMonthlyVolume(String estimatedMonthlyVolume) {
            this.estimatedMonthlyVolume = estimatedMonthlyVolume;
        }

        public Integer getRiskScore() {
            return riskScore;
        }

        public void setRiskScore(Integer riskScore) {
            this.riskScore = riskScore;
        }

        public String getRiskLevel() {
            return riskLevel;
        }

        public void setRiskLevel(String riskLevel) {
            this.riskLevel = riskLevel;
        }

        public LocalDateTime getSubmittedAt() {
            return submittedAt;
        }

        public void setSubmittedAt(LocalDateTime submittedAt) {
            this.submittedAt = submittedAt;
        }

        public LocalDateTime getReviewedAt() {
            return reviewedAt;
        }

        public void setReviewedAt(LocalDateTime reviewedAt) {
            this.reviewedAt = reviewedAt;
        }

        public String getVerificationNotes() {
            return verificationNotes;
        }

        public void setVerificationNotes(String verificationNotes) {
            this.verificationNotes = verificationNotes;
        }

        public static KycResponseBuilder builder() {
            return new KycResponseBuilder();
        }

        public static class KycResponseBuilder {
            private KycResponse r = new KycResponse();

            public KycResponseBuilder id(Long id) {
                r.id = id;
                return this;
            }

            public KycResponseBuilder userId(Long id) {
                r.userId = id;
                return this;
            }

            public KycResponseBuilder status(VerificationStatus s) {
                r.status = s;
                return this;
            }

            public KycResponseBuilder submittedAt(LocalDateTime t) {
                r.submittedAt = t;
                return this;
            }

            public KycResponse build() {
                return r;
            }
        }
    }

    public static class KycReviewRequest {
        private VerificationStatus decision;
        private String verificationNotes;
        private String rejectionReason;

        public VerificationStatus getDecision() {
            return decision;
        }

        public void setDecision(VerificationStatus decision) {
            this.decision = decision;
        }

        public String getVerificationNotes() {
            return verificationNotes;
        }

        public void setVerificationNotes(String verificationNotes) {
            this.verificationNotes = verificationNotes;
        }

        public String getRejectionReason() {
            return rejectionReason;
        }

        public void setRejectionReason(String rejectionReason) {
            this.rejectionReason = rejectionReason;
        }
    }

    public static class KycStatusResponse {
        private VerificationStatus status;
        private boolean canTrade;
        private boolean canMessage;
        private boolean canTransact;
        private String message;
        private Integer completionPercentage;
        private java.util.List<String> pendingSteps;

        public VerificationStatus getStatus() {
            return status;
        }

        public void setStatus(VerificationStatus status) {
            this.status = status;
        }

        public boolean isCanTrade() {
            return canTrade;
        }

        public void setCanTrade(boolean canTrade) {
            this.canTrade = canTrade;
        }

        public boolean isCanMessage() {
            return canMessage;
        }

        public void setCanMessage(boolean canMessage) {
            this.canMessage = canMessage;
        }

        public boolean isCanTransact() {
            return canTransact;
        }

        public void setCanTransact(boolean canTransact) {
            this.canTransact = canTransact;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Integer getCompletionPercentage() {
            return completionPercentage;
        }

        public void setCompletionPercentage(Integer completionPercentage) {
            this.completionPercentage = completionPercentage;
        }

        public java.util.List<String> getPendingSteps() {
            return pendingSteps;
        }

        public void setPendingSteps(java.util.List<String> pendingSteps) {
            this.pendingSteps = pendingSteps;
        }

        public static KycStatusResponseBuilder builder() {
            return new KycStatusResponseBuilder();
        }

        public static class KycStatusResponseBuilder {
            private KycStatusResponse r = new KycStatusResponse();

            public KycStatusResponseBuilder status(VerificationStatus s) {
                r.status = s;
                return this;
            }

            public KycStatusResponseBuilder canTrade(boolean b) {
                r.canTrade = b;
                return this;
            }

            public KycStatusResponseBuilder canMessage(boolean b) {
                r.canMessage = b;
                return this;
            }

            public KycStatusResponseBuilder canTransact(boolean b) {
                r.canTransact = b;
                return this;
            }

            public KycStatusResponseBuilder message(String m) {
                r.message = m;
                return this;
            }

            public KycStatusResponseBuilder completionPercentage(Integer p) {
                r.completionPercentage = p;
                return this;
            }

            public KycStatusResponse build() {
                return r;
            }
        }
    }
}
