package com.tradehub.marketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    private Long id;
    private Long companyId;
    private String companyName;
    private String title;
    private String description;
    private Long categoryId;
    private String categoryName;
    private List<String> images;
    private List<String> videos;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String currency;
    private Integer moq;
    private String originCountry;
    private String hsCode;
    private Map<String, String> specifications;
    private boolean isPromoted;
    private LocalDateTime promotedUntil;
    private boolean isActive;
    private Integer viewCount;
    private LocalDateTime createdAt;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        private String title;
        
        private String description;
        
        private Long categoryId;
        
        private List<String> images;
        
        private List<String> videos;
        
        @NotNull(message = "Minimum price is required")
        @Positive(message = "Price must be positive")
        private BigDecimal priceMin;
        
        private BigDecimal priceMax;
        
        private String currency;
        
        @Positive(message = "MOQ must be positive")
        private Integer moq;
        
        private String originCountry;
        
        private String hsCode;
        
        private Map<String, String> specifications;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {
        private String title;
        private String description;
        private Long categoryId;
        private List<String> images;
        private List<String> videos;
        private BigDecimal priceMin;
        private BigDecimal priceMax;
        private String currency;
        private Integer moq;
        private String originCountry;
        private String hsCode;
        private Map<String, String> specifications;
        private Boolean isActive;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SearchRequest {
        private String query;
        private Long categoryId;
        private String country;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private Boolean verified;
        private String sortBy;
        private String sortDir;
        private Integer page;
        private Integer size;
    }
}
