package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.Shipment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ShipmentDTO {
    private Long id;
    private Long rfqId;
    private Long importerId;
    private String importerName;
    private Long exporterId;
    private String exporterName;
    private Long shippingCompanyId;
    private String shippingCompanyName;
    private String origin;
    private String destination;
    private Shipment.ShippingMode mode;
    private Shipment.ShipmentStatus status;
    private LocalDate estimatedDelivery;
    private String trackingNumber;
    private List<String> documents;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRfqId() {
        return rfqId;
    }

    public void setRfqId(Long id) {
        this.rfqId = id;
    }

    public Long getImporterId() {
        return importerId;
    }

    public void setImporterId(Long id) {
        this.importerId = id;
    }

    public String getImporterName() {
        return importerName;
    }

    public void setImporterName(String n) {
        this.importerName = n;
    }

    public Long getExporterId() {
        return exporterId;
    }

    public void setExporterId(Long id) {
        this.exporterId = id;
    }

    public String getExporterName() {
        return exporterName;
    }

    public void setExporterName(String n) {
        this.exporterName = n;
    }

    public Long getShippingCompanyId() {
        return shippingCompanyId;
    }

    public void setShippingCompanyId(Long id) {
        this.shippingCompanyId = id;
    }

    public String getShippingCompanyName() {
        return shippingCompanyName;
    }

    public void setShippingCompanyName(String n) {
        this.shippingCompanyName = n;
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

    public Shipment.ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(Shipment.ShipmentStatus s) {
        this.status = s;
    }

    public LocalDate getEstimatedDelivery() {
        return estimatedDelivery;
    }

    public void setEstimatedDelivery(LocalDate d) {
        this.estimatedDelivery = d;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String n) {
        this.trackingNumber = n;
    }

    public List<String> getDocuments() {
        return documents;
    }

    public void setDocuments(List<String> d) {
        this.documents = d;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public static class CreateRequest {
        private Long rfqId;
        @NotNull(message = "Importer ID is required")
        private Long importerId;
        @NotNull(message = "Exporter ID is required")
        private Long exporterId;
        @NotBlank(message = "Origin is required")
        private String origin;
        @NotBlank(message = "Destination is required")
        private String destination;
        private Shipment.ShippingMode mode;
        private LocalDate estimatedDelivery;

        public Long getRfqId() {
            return rfqId;
        }

        public void setRfqId(Long id) {
            this.rfqId = id;
        }

        public Long getImporterId() {
            return importerId;
        }

        public void setImporterId(Long id) {
            this.importerId = id;
        }

        public Long getExporterId() {
            return exporterId;
        }

        public void setExporterId(Long id) {
            this.exporterId = id;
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

        public LocalDate getEstimatedDelivery() {
            return estimatedDelivery;
        }

        public void setEstimatedDelivery(LocalDate d) {
            this.estimatedDelivery = d;
        }
    }

    public static class UpdateStatusRequest {
        @NotNull(message = "Status is required")
        private Shipment.ShipmentStatus status;
        private String trackingNumber;
        private LocalDate estimatedDelivery;

        public Shipment.ShipmentStatus getStatus() {
            return status;
        }

        public void setStatus(Shipment.ShipmentStatus s) {
            this.status = s;
        }

        public String getTrackingNumber() {
            return trackingNumber;
        }

        public void setTrackingNumber(String n) {
            this.trackingNumber = n;
        }

        public LocalDate getEstimatedDelivery() {
            return estimatedDelivery;
        }

        public void setEstimatedDelivery(LocalDate d) {
            this.estimatedDelivery = d;
        }
    }

    public static class TrackingResponse {
        private Long shipmentId;
        private String trackingNumber;
        private Shipment.ShipmentStatus status;
        private String origin;
        private String destination;
        private LocalDate estimatedDelivery;
        private List<TrackingEvent> events;

        public Long getShipmentId() {
            return shipmentId;
        }

        public String getTrackingNumber() {
            return trackingNumber;
        }

        public Shipment.ShipmentStatus getStatus() {
            return status;
        }

        public String getOrigin() {
            return origin;
        }

        public String getDestination() {
            return destination;
        }

        public LocalDate getEstimatedDelivery() {
            return estimatedDelivery;
        }

        public List<TrackingEvent> getEvents() {
            return events;
        }

        public static TrackingResponseBuilder builder() {
            return new TrackingResponseBuilder();
        }

        public static class TrackingResponseBuilder {
            private TrackingResponse r = new TrackingResponse();

            public TrackingResponseBuilder shipmentId(Long id) {
                r.shipmentId = id;
                return this;
            }

            public TrackingResponseBuilder trackingNumber(String n) {
                r.trackingNumber = n;
                return this;
            }

            public TrackingResponseBuilder status(Shipment.ShipmentStatus s) {
                r.status = s;
                return this;
            }

            public TrackingResponseBuilder origin(String o) {
                r.origin = o;
                return this;
            }

            public TrackingResponseBuilder destination(String d) {
                r.destination = d;
                return this;
            }

            public TrackingResponseBuilder estimatedDelivery(LocalDate d) {
                r.estimatedDelivery = d;
                return this;
            }

            public TrackingResponseBuilder events(List<TrackingEvent> e) {
                r.events = e;
                return this;
            }

            public TrackingResponse build() {
                return r;
            }
        }

        public void setShipmentId(Long id) {
            this.shipmentId = id;
        }

        public void setTrackingNumber(String n) {
            this.trackingNumber = n;
        }

        public void setStatus(Shipment.ShipmentStatus s) {
            this.status = s;
        }

        public void setOrigin(String o) {
            this.origin = o;
        }

        public void setDestination(String d) {
            this.destination = d;
        }

        public void setEstimatedDelivery(LocalDate d) {
            this.estimatedDelivery = d;
        }

        public void setEvents(List<TrackingEvent> e) {
            this.events = e;
        }
    }

    public static class TrackingEvent {
        private LocalDateTime timestamp;
        private String location;
        private String description;
        private String status;

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public String getLocation() {
            return location;
        }

        public String getDescription() {
            return description;
        }

        public String getStatus() {
            return status;
        }

        public void setTimestamp(LocalDateTime t) {
            this.timestamp = t;
        }

        public void setLocation(String l) {
            this.location = l;
        }

        public void setDescription(String d) {
            this.description = d;
        }

        public void setStatus(String s) {
            this.status = s;
        }
    }

    public static ShipmentDTOBuilder builder() {
        return new ShipmentDTOBuilder();
    }

    public static class ShipmentDTOBuilder {
        private ShipmentDTO dto = new ShipmentDTO();

        public ShipmentDTOBuilder id(Long id) {
            dto.id = id;
            return this;
        }

        public ShipmentDTOBuilder rfqId(Long id) {
            dto.rfqId = id;
            return this;
        }

        public ShipmentDTOBuilder importerId(Long id) {
            dto.importerId = id;
            return this;
        }

        public ShipmentDTOBuilder importerName(String n) {
            dto.importerName = n;
            return this;
        }

        public ShipmentDTOBuilder exporterId(Long id) {
            dto.exporterId = id;
            return this;
        }

        public ShipmentDTOBuilder exporterName(String n) {
            dto.exporterName = n;
            return this;
        }

        public ShipmentDTOBuilder shippingCompanyId(Long id) {
            dto.shippingCompanyId = id;
            return this;
        }

        public ShipmentDTOBuilder shippingCompanyName(String n) {
            dto.shippingCompanyName = n;
            return this;
        }

        public ShipmentDTOBuilder origin(String o) {
            dto.origin = o;
            return this;
        }

        public ShipmentDTOBuilder destination(String d) {
            dto.destination = d;
            return this;
        }

        public ShipmentDTOBuilder mode(Shipment.ShippingMode m) {
            dto.mode = m;
            return this;
        }

        public ShipmentDTOBuilder status(Shipment.ShipmentStatus s) {
            dto.status = s;
            return this;
        }

        public ShipmentDTOBuilder estimatedDelivery(LocalDate d) {
            dto.estimatedDelivery = d;
            return this;
        }

        public ShipmentDTOBuilder trackingNumber(String n) {
            dto.trackingNumber = n;
            return this;
        }

        public ShipmentDTOBuilder documents(List<String> d) {
            dto.documents = d;
            return this;
        }

        public ShipmentDTOBuilder createdAt(LocalDateTime t) {
            dto.createdAt = t;
            return this;
        }

        public ShipmentDTO build() {
            return dto;
        }
    }
}
