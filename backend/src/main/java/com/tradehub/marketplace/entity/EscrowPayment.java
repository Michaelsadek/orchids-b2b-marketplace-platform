package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "escrow_payments")
public class EscrowPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_id")
    private RFQ rfq;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id", nullable = false)
    private User payer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payee_id", nullable = false)
    private User payee;

    @Column(name = "total_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "released_amount", precision = 12, scale = 2)
    private BigDecimal releasedAmount;

    @Column(name = "held_amount", precision = 12, scale = 2)
    private BigDecimal heldAmount;

    @Column(name = "platform_fee", precision = 12, scale = 2)
    private BigDecimal platformFee;

    @Column(name = "platform_fee_percent", precision = 5, scale = 2)
    private BigDecimal platformFeePercent;

    @Column(length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EscrowStatus status;

    @Column(name = "stripe_payment_intent_id")
    private String stripePaymentIntentId;

    @Column(name = "stripe_transfer_group")
    private String stripeTransferGroup;

    @Column(name = "stripe_charge_id")
    private String stripeChargeId;

    @Column(name = "stripe_client_secret")
    private String stripeClientSecret;

    @Column(name = "stripe_customer_id")
    private String stripeCustomerId;

    @OneToMany(mappedBy = "escrowPayment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PaymentMilestone> milestones = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "funded_at")
    private LocalDateTime fundedAt;

    @Column(name = "refund_reason")
    private String refundReason;

    @Column(name = "stripe_refund_id")
    private String stripeRefundId;

    public enum EscrowStatus {
        PENDING, PAYMENT_INITIATED, FUNDED, PARTIALLY_RELEASED, FULLY_RELEASED, DISPUTED, REFUNDED, CANCELLED
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RFQ getRfq() {
        return rfq;
    }

    public void setRfq(RFQ r) {
        this.rfq = r;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public void setShipment(Shipment s) {
        this.shipment = s;
    }

    public User getPayer() {
        return payer;
    }

    public void setPayer(User u) {
        this.payer = u;
    }

    public User getPayee() {
        return payee;
    }

    public void setPayee(User u) {
        this.payee = u;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal a) {
        this.totalAmount = a;
    }

    public BigDecimal getReleasedAmount() {
        return releasedAmount;
    }

    public void setReleasedAmount(BigDecimal a) {
        this.releasedAmount = a;
    }

    public BigDecimal getHeldAmount() {
        return heldAmount;
    }

    public void setHeldAmount(BigDecimal a) {
        this.heldAmount = a;
    }

    public BigDecimal getPlatformFee() {
        return platformFee;
    }

    public void setPlatformFee(BigDecimal f) {
        this.platformFee = f;
    }

    public BigDecimal getPlatformFeePercent() {
        return platformFeePercent;
    }

    public void setPlatformFeePercent(BigDecimal p) {
        this.platformFeePercent = p;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String c) {
        this.currency = c;
    }

    public EscrowStatus getStatus() {
        return status;
    }

    public void setStatus(EscrowStatus s) {
        this.status = s;
    }

    public String getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public void setStripePaymentIntentId(String id) {
        this.stripePaymentIntentId = id;
    }

    public String getStripeTransferGroup() {
        return stripeTransferGroup;
    }

    public void setStripeTransferGroup(String g) {
        this.stripeTransferGroup = g;
    }

    public String getStripeChargeId() {
        return stripeChargeId;
    }

    public void setStripeChargeId(String id) {
        this.stripeChargeId = id;
    }

    public String getStripeClientSecret() {
        return stripeClientSecret;
    }

    public void setStripeClientSecret(String s) {
        this.stripeClientSecret = s;
    }

    public String getStripeCustomerId() {
        return stripeCustomerId;
    }

    public void setStripeCustomerId(String id) {
        this.stripeCustomerId = id;
    }

    public List<PaymentMilestone> getMilestones() {
        return milestones;
    }

    public void setMilestones(List<PaymentMilestone> m) {
        this.milestones = m;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime t) {
        this.updatedAt = t;
    }

    public LocalDateTime getFundedAt() {
        return fundedAt;
    }

    public void setFundedAt(LocalDateTime t) {
        this.fundedAt = t;
    }

    public String getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(String r) {
        this.refundReason = r;
    }

    public String getStripeRefundId() {
        return stripeRefundId;
    }

    public void setStripeRefundId(String id) {
        this.stripeRefundId = id;
    }

    public static EscrowPaymentBuilder builder() {
        return new EscrowPaymentBuilder();
    }

    public static class EscrowPaymentBuilder {
        private EscrowPayment p = new EscrowPayment();

        public EscrowPaymentBuilder id(Long id) {
            p.id = id;
            return this;
        }

        public EscrowPaymentBuilder rfq(RFQ r) {
            p.rfq = r;
            return this;
        }

        public EscrowPaymentBuilder shipment(Shipment s) {
            p.shipment = s;
            return this;
        }

        public EscrowPaymentBuilder payer(User u) {
            p.payer = u;
            return this;
        }

        public EscrowPaymentBuilder payee(User u) {
            p.payee = u;
            return this;
        }

        public EscrowPaymentBuilder totalAmount(BigDecimal a) {
            p.totalAmount = a;
            return this;
        }

        public EscrowPaymentBuilder releasedAmount(BigDecimal a) {
            p.releasedAmount = a;
            return this;
        }

        public EscrowPaymentBuilder heldAmount(BigDecimal a) {
            p.heldAmount = a;
            return this;
        }

        public EscrowPaymentBuilder currency(String c) {
            p.currency = c;
            return this;
        }

        public EscrowPaymentBuilder status(EscrowStatus s) {
            p.status = s;
            return this;
        }

        public EscrowPaymentBuilder milestones(List<PaymentMilestone> m) {
            p.milestones = m;
            return this;
        }

        public EscrowPayment build() {
            return p;
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null)
            status = EscrowStatus.PENDING;
        if (releasedAmount == null)
            releasedAmount = BigDecimal.ZERO;
        if (heldAmount == null)
            heldAmount = totalAmount;
        if (currency == null)
            currency = "USD";
        if (platformFeePercent == null)
            platformFeePercent = new BigDecimal("2.50");
        if (platformFee == null && totalAmount != null) {
            platformFee = totalAmount.multiply(platformFeePercent).divide(new BigDecimal("100"));
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
