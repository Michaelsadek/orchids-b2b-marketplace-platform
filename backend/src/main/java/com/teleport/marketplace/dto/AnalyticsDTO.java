package com.teleport.marketplace.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;

public class AnalyticsDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InvestorDashboardResponse {
        private long activeUsers;
        private long activeCompanies;
        private BigDecimal monthlyGMV;
        private BigDecimal averageEscrowValue;
        private BigDecimal conversionRate;
        private Map<String, BigDecimal> revenueByStream;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OperationalHealthResponse {
        private String status;
        private int pendingKyc;
        private int activeDisputes;
        private double systemUptime;
        private Map<String, Boolean> featureFlags;
    }
}
