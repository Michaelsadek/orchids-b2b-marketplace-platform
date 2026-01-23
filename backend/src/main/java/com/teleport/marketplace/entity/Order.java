package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity
 * 
 * Represents a confirmed transaction between buyer and seller.
 * Links RFQ acceptance to payment, documents, and shipment.
 * 
 * Follows ICC Incoterms 2020 for trade term definitions.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", unique = true, nullable = false)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_id", nullable = false)
    private RFQ rfq;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_bid_id", nullable = false)
    private RFQBid bid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_company_id", nullable = false)
    private Company buyerCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_company_id", nullable = false)
    private Company sellerCompany;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Column(length = 3)
    @Builder.Default
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING_PAYMENT;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Incoterms incoterms = Incoterms.FOB;

    private LocalDate expectedDeliveryDate;
    private LocalDate actualDeliveryDate;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escrow_id")
    private EscrowPayment escrow;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderDocument> documents = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ShipmentMilestone> milestones = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ============================================================
    // ENUMS
    // ============================================================

    public enum OrderStatus {
        PENDING_PAYMENT("Pending Payment"),
        PAYMENT_RECEIVED("Payment Received"),
        DOCUMENTS_PENDING("Documents Pending"),
        DOCUMENTS_COMPLETE("Documents Complete"),
        PROCESSING("Processing"),
        GOODS_READY("Goods Ready"),
        SHIPPED("Shipped"),
        IN_TRANSIT("In Transit"),
        CUSTOMS_CLEARANCE("Customs Clearance"),
        DELIVERED("Delivered"),
        COMPLETED("Completed"),
        CANCELLED("Cancelled"),
        DISPUTED("Disputed");

        private final String displayName;

        OrderStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * ICC Incoterms 2020
     * https://iccwbo.org/resources-for-business/incoterms-rules/incoterms-2020/
     */
    public enum Incoterms {
        EXW("Ex Works"),
        FCA("Free Carrier"),
        CPT("Carriage Paid To"),
        CIP("Carriage and Insurance Paid To"),
        DAP("Delivered at Place"),
        DPU("Delivered at Place Unloaded"),
        DDP("Delivered Duty Paid"),
        FAS("Free Alongside Ship"),
        FOB("Free on Board"),
        CFR("Cost and Freight"),
        CIF("Cost, Insurance and Freight");

        private final String description;

        Incoterms(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // ============================================================
    // BUSINESS LOGIC
    // ============================================================

    public boolean areAllMandatoryDocumentsComplete() {
        return documents.stream()
                .filter(OrderDocument::getIsMandatory)
                .allMatch(doc -> doc.getStatus() == OrderDocument.DocumentStatus.VERIFIED);
    }

    public long getMissingDocumentCount() {
        return documents.stream()
                .filter(OrderDocument::getIsMandatory)
                .filter(doc -> doc.getStatus() != OrderDocument.DocumentStatus.VERIFIED)
                .count();
    }

    public boolean canProceedToShipment() {
        return status != OrderStatus.PENDING_PAYMENT
                && status != OrderStatus.CANCELLED
                && status != OrderStatus.DISPUTED
                && areAllMandatoryDocumentsComplete();
    }

    public void updateStatus(OrderStatus newStatus) {
        this.status = newStatus;
    }

    public static String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" +
                String.format("%04d", (int) (Math.random() * 10000));
    }
}
