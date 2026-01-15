package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rfqs")
public class RFQ {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @ManyToOne
    private User importer;

    @ManyToMany
    private java.util.Set<User> targetExporters;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(nullable = false)
    private String productCategory;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private String unit;

    private BigDecimal targetPrice;

    @Column(nullable = false)
    private String destinationCountry;

    @Enumerated(EnumType.STRING)
    private RfqStatus status = RfqStatus.OPEN;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public User getImporter() {
        return importer;
    }

    public void setImporter(User importer) {
        this.importer = importer;
    }

    public java.util.Set<User> getTargetExporters() {
        return targetExporters;
    }

    public void setTargetExporters(java.util.Set<User> exporters) {
        this.targetExporters = exporters;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String d) {
        this.description = d;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String c) {
        this.productCategory = c;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer q) {
        this.quantity = q;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String u) {
        this.unit = u;
    }

    public BigDecimal getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(BigDecimal p) {
        this.targetPrice = p;
    }

    public String getDestinationCountry() {
        return destinationCountry;
    }

    public void setDestinationCountry(String c) {
        this.destinationCountry = c;
    }

    public RfqStatus getStatus() {
        return status;
    }

    public void setStatus(RfqStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime t) {
        this.expiresAt = t;
    }

    public User getCreatedBy() {
        return creator;
    }

    public static RFQBuilder builder() {
        return new RFQBuilder();
    }

    public static class RFQBuilder {
        private RFQ rfq = new RFQ();

        public RFQBuilder id(Long id) {
            rfq.id = id;
            return this;
        }

        public RFQBuilder creator(User u) {
            rfq.creator = u;
            return this;
        }

        public RFQBuilder importer(User u) {
            rfq.importer = u;
            return this;
        }

        public RFQBuilder title(String t) {
            rfq.title = t;
            return this;
        }

        public RFQBuilder description(String d) {
            rfq.description = d;
            return this;
        }

        public RFQBuilder productCategory(String c) {
            rfq.productCategory = c;
            return this;
        }

        public RFQBuilder quantity(Integer q) {
            rfq.quantity = q;
            return this;
        }

        public RFQBuilder unit(String u) {
            rfq.unit = u;
            return this;
        }

        public RFQBuilder targetPrice(BigDecimal p) {
            rfq.targetPrice = p;
            return this;
        }

        public RFQBuilder destinationCountry(String c) {
            rfq.destinationCountry = c;
            return this;
        }

        public RFQBuilder status(RfqStatus s) {
            rfq.status = s;
            return this;
        }

        public RFQBuilder expiresAt(LocalDateTime t) {
            rfq.expiresAt = t;
            return this;
        }

        public RFQ build() {
            return rfq;
        }
    }

    public enum RfqStatus {
        OPEN, CLOSED, CANCELLED, AWARDED
    }
}
