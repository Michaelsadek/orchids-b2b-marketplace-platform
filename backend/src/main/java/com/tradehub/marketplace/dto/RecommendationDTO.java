package com.tradehub.marketplace.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

public class RecommendationDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecommendationRequest {
        private String productCategory;
        private String originCountry;
        private String destinationCountry;
        private BigDecimal budget;
        private Integer quantity;
        private Long userId;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExporterRecommendation {
        private Long companyId;
        private String companyName;
        private String country;
        private BigDecimal trustScore;
        private Integer completedTransactions;
        private Double matchScore;
        private List<String> badges;
        private String matchReason;
        private BigDecimal avgPrice;
        private Integer responseTime;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShippingRecommendation {
        private Long companyId;
        private String companyName;
        private BigDecimal trustScore;
        private Double matchScore;
        private String matchReason;
        private Integer estimatedDays;
        private BigDecimal estimatedPrice;
        private String currency;
        private List<String> availableModes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductRecommendation {
        private Long productId;
        private String title;
        private Long companyId;
        private String companyName;
        private String category;
        private BigDecimal priceMin;
        private BigDecimal priceMax;
        private String currency;
        private Double matchScore;
        private String matchReason;
        private String imageUrl;
        private Boolean isVerifiedSupplier;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecommendationResponse {
        private List<ExporterRecommendation> recommendedExporters;
        private List<ShippingRecommendation> recommendedShipping;
        private List<ProductRecommendation> similarProducts;
        private String searchCriteria;
    }
}
