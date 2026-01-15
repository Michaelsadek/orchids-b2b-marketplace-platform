package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.ComplianceRule;
import com.tradehub.marketplace.entity.RestrictedProduct;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class ComplianceDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComplianceCheckRequest {
        @NotBlank(message = "Origin country is required")
        private String originCountry;
        
        @NotBlank(message = "Destination country is required")
        private String destinationCountry;
        
        private String productCategory;
        private String hsCode;
        private Long productId;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComplianceCheckResponse {
        private String originCountry;
        private String destinationCountry;
        private String productCategory;
        private String hsCode;
        private Boolean isCompliant;
        private Boolean hasRestrictions;
        private Boolean requiresLicense;
        private Boolean requiresPermit;
        private List<ComplianceRuleDTO> applicableRules;
        private List<RestrictedProductDTO> restrictions;
        private List<String> requiredDocuments;
        private List<ComplianceWarning> warnings;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComplianceWarning {
        private ComplianceRule.SeverityLevel severity;
        private String title;
        private String message;
        private String legalReference;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComplianceRuleDTO {
        private Long id;
        private String originCountry;
        private String destinationCountry;
        private String productCategory;
        private String hsCodePattern;
        private ComplianceRule.RuleType ruleType;
        private String title;
        private String description;
        private List<String> requiredDocuments;
        private Boolean licenseRequired;
        private String licenseType;
        private Boolean permitRequired;
        private String permitType;
        private ComplianceRule.SeverityLevel severityLevel;
        private Boolean isActive;
        private LocalDateTime effectiveFrom;
        private LocalDateTime effectiveUntil;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateComplianceRuleRequest {
        private String originCountry;
        private String destinationCountry;
        private String productCategory;
        private String hsCodePattern;
        
        @NotNull(message = "Rule type is required")
        private ComplianceRule.RuleType ruleType;
        
        @NotBlank(message = "Title is required")
        private String title;
        
        private String description;
        private List<String> requiredDocuments;
        private Boolean licenseRequired;
        private String licenseType;
        private Boolean permitRequired;
        private String permitType;
        private ComplianceRule.SeverityLevel severityLevel;
        private LocalDateTime effectiveFrom;
        private LocalDateTime effectiveUntil;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RestrictedProductDTO {
        private Long id;
        private String name;
        private String description;
        private String hsCode;
        private String productCategory;
        private RestrictedProduct.RestrictionType restrictionType;
        private List<String> restrictedCountries;
        private String restrictionReason;
        private String legalReference;
        private Boolean isActive;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRestrictedProductRequest {
        @NotBlank(message = "Product name is required")
        private String name;
        
        private String description;
        private String hsCode;
        private String productCategory;
        
        @NotNull(message = "Restriction type is required")
        private RestrictedProduct.RestrictionType restrictionType;
        
        private List<String> restrictedCountries;
        private String restrictionReason;
        private String legalReference;
    }
}
