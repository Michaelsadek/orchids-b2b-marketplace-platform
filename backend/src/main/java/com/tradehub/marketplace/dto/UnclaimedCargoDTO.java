package com.tradehub.marketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnclaimedCargoDTO {
    private Long id;
    private Long shippingCompanyId;
    private String shippingCompanyName;
    private String title;
    private String description;
    private String category;
    private List<String> images;
    private BigDecimal originalValue;
    private BigDecimal discountedPrice;
    private String currency;
    private BigDecimal weight;
    private BigDecimal volume;
    private String location;
    private LocalDate availableUntil;
    private boolean isSold;
    private LocalDateTime createdAt;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        private String title;
        
        private String description;
        
        private String category;
        
        private List<String> images;
        
        private BigDecimal originalValue;
        
        @NotNull(message = "Discounted price is required")
        @Positive(message = "Discounted price must be positive")
        private BigDecimal discountedPrice;
        
        private String currency;
        
        private BigDecimal weight;
        
        private BigDecimal volume;
        
        private String location;
        
        private LocalDate availableUntil;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {
        private String title;
        private String description;
        private String category;
        private List<String> images;
        private BigDecimal originalValue;
        private BigDecimal discountedPrice;
        private String currency;
        private BigDecimal weight;
        private BigDecimal volume;
        private String location;
        private LocalDate availableUntil;
    }
}
