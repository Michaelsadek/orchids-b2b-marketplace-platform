package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.MarketInsight;
import com.tradehub.marketplace.entity.PriceHistory;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class MarketInsightDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PriceHistoryDTO {
        private Long id;
        private Long productId;
        private String productTitle;
        private String productCategory;
        private String hsCode;
        private String originCountry;
        private String destinationCountry;
        private BigDecimal price;
        private String currency;
        private Integer quantity;
        private String unit;
        private PriceHistory.PriceType priceType;
        private LocalDate recordDate;
        private PriceHistory.SourceType sourceType;
        private Long sourceId;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PriceTrendDTO {
        private String category;
        private String originCountry;
        private String destinationCountry;
        private LocalDate startDate;
        private LocalDate endDate;
        private BigDecimal avgPrice;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private BigDecimal priceChange;
        private BigDecimal priceChangePercent;
        private List<PricePointDTO> pricePoints;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PricePointDTO {
        private LocalDate date;
        private BigDecimal price;
        private Integer dataPoints;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InsightDTO {
        private Long id;
        private String productCategory;
        private String originCountry;
        private String destinationCountry;
        private LocalDate periodStart;
        private LocalDate periodEnd;
        private MarketInsight.PeriodType periodType;
        private BigDecimal avgPrice;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private BigDecimal priceChangePercent;
        private Integer rfqCount;
        private Integer bidCount;
        private Integer transactionCount;
        private BigDecimal totalVolume;
        private MarketInsight.DemandIndicator demandIndicator;
        private Boolean isPremiumContent;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MarketOverviewDTO {
        private List<CategoryInsightDTO> topCategories;
        private List<CountryTradeDTO> topTradeRoutes;
        private List<TrendingProductDTO> trendingProducts;
        private BigDecimal totalVolume;
        private Integer totalRFQs;
        private Integer totalTransactions;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryInsightDTO {
        private String category;
        private BigDecimal avgPrice;
        private Integer rfqCount;
        private MarketInsight.DemandIndicator demandLevel;
        private BigDecimal priceChangePercent;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CountryTradeDTO {
        private String originCountry;
        private String destinationCountry;
        private Integer transactionCount;
        private BigDecimal totalVolume;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TrendingProductDTO {
        private Long productId;
        private String productTitle;
        private String category;
        private BigDecimal avgPrice;
        private Integer inquiryCount;
        private Integer viewCount;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PriceHistoryRequest {
        private String category;
        private String originCountry;
        private String destinationCountry;
        private LocalDate startDate;
        private LocalDate endDate;
        private MarketInsight.PeriodType periodType;
    }
}
