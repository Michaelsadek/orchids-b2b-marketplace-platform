package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction fee record for platform commissions.
 */
@Entity
@Table(name = "transaction_fees")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "escrow_id")
    private Long escrowId;

    @Column(name = "seller_company_id")
    private Long sellerCompanyId;

    @Column(name = "buyer_company_id")
    private Long buyerCompanyId;

    @Column(name = "transaction_amount", precision = 14, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "fee_rate", precision = 5, scale = 4)
    private BigDecimal feeRate;

    @Column(name = "fee_amount", precision = 12, scale = 2)
    private BigDecimal feeAmount;

    @Column(name = "currency")
    private String currency = "USD";

    @Column(name = "status")
    private String status = "PENDING"; // PENDING, COLLECTED, WAIVED, REFUNDED

    @Column(name = "collected_at")
    private LocalDateTime collectedAt;

    @Column(name = "stripe_transfer_id")
    private String stripeTransferId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
