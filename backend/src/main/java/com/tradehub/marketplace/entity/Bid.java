package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bids")
public class Bid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "rfq_id", nullable = false)
    private RFQ rfq;

    @ManyToOne
    @JoinColumn(name = "bidder_id", nullable = false)
    private User bidder;

    @Column(nullable = false)
    private BigDecimal offeredPrice;

    private String deliveryTimeline;

    @Column(columnDefinition = "TEXT")
    private String termsAndConditions;

    @Enumerated(EnumType.STRING)
    private BidStatus status = BidStatus.PENDING;

    @CreationTimestamp
    private LocalDateTime createdAt;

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

    public User getBidder() {
        return bidder;
    }

    public void setBidder(User bidder) {
        this.bidder = bidder;
    }

    public BigDecimal getOfferedPrice() {
        return offeredPrice;
    }

    public void setOfferedPrice(BigDecimal offeredPrice) {
        this.offeredPrice = offeredPrice;
    }

    public String getDeliveryTimeline() {
        return deliveryTimeline;
    }

    public void setDeliveryTimeline(String d) {
        this.deliveryTimeline = d;
    }

    public String getTermsAndConditions() {
        return termsAndConditions;
    }

    public void setTermsAndConditions(String t) {
        this.termsAndConditions = t;
    }

    public BidStatus getStatus() {
        return status;
    }

    public void setStatus(BidStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public static BidBuilder builder() {
        return new BidBuilder();
    }

    public static class BidBuilder {
        private Bid bid = new Bid();

        public BidBuilder id(Long id) {
            bid.id = id;
            return this;
        }

        public BidBuilder rfq(RFQ rfq) {
            bid.rfq = rfq;
            return this;
        }

        public BidBuilder bidder(User bidder) {
            bid.bidder = bidder;
            return this;
        }

        public BidBuilder offeredPrice(BigDecimal price) {
            bid.offeredPrice = price;
            return this;
        }

        public BidBuilder deliveryTimeline(String t) {
            bid.deliveryTimeline = t;
            return this;
        }

        public BidBuilder termsAndConditions(String t) {
            bid.termsAndConditions = t;
            return this;
        }

        public BidBuilder status(BidStatus s) {
            bid.status = s;
            return this;
        }

        public Bid build() {
            return bid;
        }
    }

    public enum BidStatus {
        PENDING, ACCEPTED, REJECTED
    }

    public Company getExporter() {
        return this.bidder != null ? this.bidder.getCompany() : null;
    }
}
