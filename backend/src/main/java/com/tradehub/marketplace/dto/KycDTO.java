package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.VerificationStatus;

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

        public String getTradeIntentDeclaration() {
            return tradeIntentDeclaration;
        }

        public void setTradeIntentDeclaration(String d) {
            this.tradeIntentDeclaration = d;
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

        public void setId(Long id) {
            this.id = id;
        }

        public void setUserId(Long id) {
            this.userId = id;
        }

        public void setStatus(VerificationStatus s) {
            this.status = s;
        }

        public void setSubmittedAt(LocalDateTime t) {
            this.submittedAt = t;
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

        public void setDecision(VerificationStatus d) {
            this.decision = d;
        }

        public String getVerificationNotes() {
            return verificationNotes;
        }

        public void setVerificationNotes(String n) {
            this.verificationNotes = n;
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
