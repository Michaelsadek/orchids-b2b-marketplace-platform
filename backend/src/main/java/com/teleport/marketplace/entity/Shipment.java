package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "escrow_id", nullable = false)
    private EscrowTransaction escrow;

    private String trackingNumber;
    private String carrierName;

    @Enumerated(EnumType.STRING)
    private ShipmentStatus status = ShipmentStatus.PENDING;

    private LocalDateTime estimatedDelivery;
    private LocalDateTime actualDelivery;

    @ManyToOne
    @JoinColumn(name = "shipping_company_id")
    private Company shippingCompany;

    @OneToOne
    @JoinColumn(name = "rfq_id")
    private RFQ rfq;

    @OneToOne
    @JoinColumn(name = "rfq_bid_id")
    private RFQBid bid;

    @Enumerated(EnumType.STRING)
    private ShippingMode shippingMode;

    public enum ShipmentStatus {
        PENDING, SHIPPED, IN_CUSTOMS, DELIVERED, RETURNED
    }

    public enum ShippingMode {
        AIR, SEA, LAND, RAIL
    }

    // Missing fields for Service compatibility
    private String origin;
    private String destination;

    @ManyToOne
    private User importer;

    @ManyToOne
    private User exporter;

    @ElementCollection
    private java.util.List<Document> documents;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EscrowTransaction getEscrow() {
        return escrow;
    }

    public void setEscrow(EscrowTransaction escrow) {
        this.escrow = escrow;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getCarrierName() {
        return carrierName;
    }

    public void setCarrierName(String carrierName) {
        this.carrierName = carrierName;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public Company getShippingCompany() {
        return shippingCompany;
    }

    public void setShippingCompany(Company shippingCompany) {
        this.shippingCompany = shippingCompany;
    }

    public RFQ getRfq() {
        return rfq;
    }

    public void setRfq(RFQ rfq) {
        this.rfq = rfq;
    }

    public RFQBid getBid() {
        return bid;
    }

    public void setBid(RFQBid bid) {
        this.bid = bid;
    }

    public User getImporter() {
        return importer;
    }

    public void setImporter(User importer) {
        this.importer = importer;
    }

    public User getExporter() {
        return exporter;
    }

    public void setExporter(User exporter) {
        this.exporter = exporter;
    }

    public ShippingMode getMode() {
        return shippingMode;
    }

    public static ShipmentBuilder builder() {
        return new ShipmentBuilder();
    }

    public static class ShipmentBuilder {
        private Shipment shipment = new Shipment();

        public ShipmentBuilder id(Long id) {
            shipment.id = id;
            return this;
        }

        public ShipmentBuilder trackingNumber(String s) {
            shipment.trackingNumber = s;
            return this;
        }

        public Shipment build() {
            return shipment;
        }
    }
}
