package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "escrow_transactions")
public class EscrowTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "rfq_id")
    private RFQ rfq;

    @ManyToOne
    @JoinColumn(name = "rfq_bid_id")
    private RFQBid rfqBid;

    @ManyToOne
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(unique = true)
    private String stripePaymentIntentId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(length = 3)
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    private EscrowStatus escrowStatus = EscrowStatus.PENDING;

    @Column(columnDefinition = "JSON")
    private String milestonesConfig;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime releasedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RFQ getRfq() {
        return rfq;
    }

    public void setRfq(RFQ rfq) {
        this.rfq = rfq;
    }

    public RFQBid getRfqBid() {
        return rfqBid;
    }

    public void setRfqBid(RFQBid bid) {
        this.rfqBid = bid;
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User b) {
        this.buyer = b;
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User s) {
        this.seller = s;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal a) {
        this.amount = a;
    }

    public EscrowStatus getEscrowStatus() {
        return escrowStatus;
    }

    public void setEscrowStatus(EscrowStatus s) {
        this.escrowStatus = s;
    }

    public String getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public void setStripePaymentIntentId(String id) {
        this.stripePaymentIntentId = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public LocalDateTime getReleasedAt() {
        return releasedAt;
    }

    public void setReleasedAt(LocalDateTime t) {
        this.releasedAt = t;
    }

    public String getMilestonesConfig() {
        return milestonesConfig;
    }

    public void setMilestonesConfig(String c) {
        this.milestonesConfig = c;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String c) {
        this.currency = c;
    }

    public static EscrowTransactionBuilder builder() {
        return new EscrowTransactionBuilder();
    }

    public static class EscrowTransactionBuilder {
        private EscrowTransaction t = new EscrowTransaction();

        public EscrowTransactionBuilder id(Long id) {
            t.id = id;
            return this;
        }

        public EscrowTransactionBuilder rfq(RFQ r) {
            t.rfq = r;
            return this;
        }

        public EscrowTransactionBuilder rfqBid(RFQBid b) {
            t.rfqBid = b;
            return this;
        }

        public EscrowTransactionBuilder buyer(User b) {
            t.buyer = b;
            return this;
        }

        public EscrowTransactionBuilder seller(User s) {
            t.seller = s;
            return this;
        }

        public EscrowTransactionBuilder amount(BigDecimal a) {
            t.amount = a;
            return this;
        }

        public EscrowTransactionBuilder currency(String c) {
            t.currency = c;
            return this;
        }

        public EscrowTransactionBuilder escrowStatus(EscrowStatus s) {
            t.escrowStatus = s;
            return this;
        }

        public EscrowTransactionBuilder stripePaymentIntentId(String id) {
            t.stripePaymentIntentId = id;
            return this;
        }

        public EscrowTransactionBuilder milestonesConfig(String c) {
            t.milestonesConfig = c;
            return this;
        }

        public EscrowTransactionBuilder createdAt(LocalDateTime time) {
            this.t.createdAt = time;
            return this;
        }

        public EscrowTransactionBuilder releasedAt(LocalDateTime time) {
            this.t.releasedAt = time;
            return this;
        }

        public EscrowTransaction build() {
            return t;
        }
    }

    public enum EscrowStatus {
        PENDING, FUNDED, IN_TRANSIT, DISPUTED, RELEASED, REFUNDED
    }
}
