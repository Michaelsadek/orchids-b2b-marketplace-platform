package com.tradehub.marketplace.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

public class SubscriptionDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanResponse {
        private Long id;
        private String name;
        private BigDecimal monthlyPrice;
        private BigDecimal yearlyPrice;
        private Integer rfqLimit;
        private Integer productLimit;
        private Double commissionRate;
        private String featuresJson;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubscribeRequest {
        private String planName;
        private String paymentMethodId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanySubscriptionResponse {
        private String planName;
        private String status;
        private String startDate;
        private String endDate;
        private boolean autoRenew;
    }
}
