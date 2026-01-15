package com.tradehub.marketplace.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "shipping_routes")
public class ShippingRoute extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String origin;

    @Column(nullable = false)
    private String destination;

    @Enumerated(EnumType.STRING)
    private Shipment.ShippingMode mode;

    @Column(name = "estimated_days")
    private Integer estimatedDays;

    @Column(name = "is_active")
    private boolean isActive = true;

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company c) {
        this.company = c;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String o) {
        this.origin = o;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String d) {
        this.destination = d;
    }

    public Shipment.ShippingMode getMode() {
        return mode;
    }

    public void setMode(Shipment.ShippingMode m) {
        this.mode = m;
    }

    public Integer getEstimatedDays() {
        return estimatedDays;
    }

    public void setEstimatedDays(Integer d) {
        this.estimatedDays = d;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean a) {
        this.isActive = a;
    }

    public static ShippingRouteBuilder builder() {
        return new ShippingRouteBuilder();
    }

    public static class ShippingRouteBuilder {
        private ShippingRoute r = new ShippingRoute();

        public ShippingRouteBuilder company(Company c) {
            r.company = c;
            return this;
        }

        public ShippingRouteBuilder origin(String o) {
            r.origin = o;
            return this;
        }

        public ShippingRouteBuilder destination(String d) {
            r.destination = d;
            return this;
        }

        public ShippingRouteBuilder mode(Shipment.ShippingMode m) {
            r.mode = m;
            return this;
        }

        public ShippingRouteBuilder estimatedDays(Integer d) {
            r.estimatedDays = d;
            return this;
        }

        public ShippingRouteBuilder isActive(boolean a) {
            r.isActive = a;
            return this;
        }

        public ShippingRoute build() {
            return r;
        }
    }
}
