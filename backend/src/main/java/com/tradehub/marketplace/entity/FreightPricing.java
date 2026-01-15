package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "freight_pricing")
public class FreightPricing extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private ShippingRoute route;

    @Enumerated(EnumType.STRING)
    private Shipment.ShippingMode mode;

    @Column(name = "base_price", precision = 12, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "price_per_kg", precision = 10, scale = 4)
    private BigDecimal pricePerKg;

    @Column(name = "price_per_cbm", precision = 10, scale = 4)
    private BigDecimal pricePerCbm;

    @Column(length = 3)
    private String currency = "USD";

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company c) {
        this.company = c;
    }

    public ShippingRoute getRoute() {
        return route;
    }

    public void setRoute(ShippingRoute r) {
        this.route = r;
    }

    public Shipment.ShippingMode getMode() {
        return mode;
    }

    public void setMode(Shipment.ShippingMode m) {
        this.mode = m;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal p) {
        this.basePrice = p;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public void setPricePerKg(BigDecimal p) {
        this.pricePerKg = p;
    }

    public BigDecimal getPricePerCbm() {
        return pricePerCbm;
    }

    public void setPricePerCbm(BigDecimal p) {
        this.pricePerCbm = p;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String c) {
        this.currency = c;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate d) {
        this.validFrom = d;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDate d) {
        this.validTo = d;
    }

    public static FreightPricingBuilder builder() {
        return new FreightPricingBuilder();
    }

    public static class FreightPricingBuilder {
        private FreightPricing p = new FreightPricing();

        public FreightPricingBuilder company(Company c) {
            p.company = c;
            return this;
        }

        public FreightPricingBuilder route(ShippingRoute r) {
            p.route = r;
            return this;
        }

        public FreightPricingBuilder mode(Shipment.ShippingMode m) {
            p.mode = m;
            return this;
        }

        public FreightPricingBuilder basePrice(BigDecimal pr) {
            p.basePrice = pr;
            return this;
        }

        public FreightPricingBuilder pricePerKg(BigDecimal pr) {
            p.pricePerKg = pr;
            return this;
        }

        public FreightPricingBuilder pricePerCbm(BigDecimal pr) {
            p.pricePerCbm = pr;
            return this;
        }

        public FreightPricingBuilder currency(String c) {
            p.currency = c;
            return this;
        }

        public FreightPricingBuilder validFrom(LocalDate d) {
            p.validFrom = d;
            return this;
        }

        public FreightPricingBuilder validTo(LocalDate d) {
            p.validTo = d;
            return this;
        }

        public FreightPricing build() {
            return p;
        }
    }
}
