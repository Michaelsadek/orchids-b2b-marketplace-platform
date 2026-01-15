package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.EscrowPayment;
import com.tradehub.marketplace.entity.PaymentMilestone;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class EscrowDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EscrowPaymentDTO {
        private Long id;
        private Long rfqId;
        private Long shipmentId;
        private Long payerId;
        private String payerName;
        private Long payeeId;
        private String payeeName;
        private BigDecimal totalAmount;
        private BigDecimal releasedAmount;
        private BigDecimal heldAmount;
        private BigDecimal platformFee;
        private BigDecimal platformFeePercent;
        private String currency;
        private EscrowPayment.EscrowStatus status;
        private String stripePaymentIntentId;
        private String stripeTransferGroup;
        private List<MilestoneDTO> milestones;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime fundedAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateEscrowRequest {
        private Long rfqId;
        private Long shipmentId;
        
        @NotNull(message = "Payee ID is required")
        private Long payeeId;
        
        @NotNull(message = "Total amount is required")
        @Positive(message = "Total amount must be positive")
        private BigDecimal totalAmount;
        
        private String currency;
        private List<CreateMilestoneRequest> milestones;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MilestoneDTO {
        private Long id;
        private Long escrowPaymentId;
        private PaymentMilestone.MilestoneType milestoneType;
        private String name;
        private String description;
        private BigDecimal amount;
        private BigDecimal percentage;
        private Integer sequenceOrder;
        private PaymentMilestone.MilestoneStatus status;
        private LocalDateTime completedAt;
        private String completedByName;
        private LocalDateTime releasedAt;
        private String releasedByName;
        private String notes;
        private String stripeTransferId;
        private String stripeTransferStatus;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateMilestoneRequest {
        @NotNull(message = "Milestone type is required")
        private PaymentMilestone.MilestoneType milestoneType;
        
        private String name;
        private String description;
        
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private BigDecimal amount;
        
        private BigDecimal percentage;
        private Integer sequenceOrder;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CompleteMilestoneRequest {
        private String notes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReleaseMilestoneRequest {
        private String notes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FundEscrowRequest {
        private String transactionReference;
        private String notes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EscrowSummary {
        private Long totalEscrows;
        private BigDecimal totalHeldAmount;
        private BigDecimal totalReleasedAmount;
        private Long pendingReleases;
        private Long disputedEscrows;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RefundRequest {
        private String reason;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentIntentResponse {
        private String clientSecret;
        private String paymentIntentId;
        private String transferGroup;
        private Long escrowId;
    }
}
