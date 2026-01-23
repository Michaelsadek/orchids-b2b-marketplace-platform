package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.Shipment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FreightDTO {

    public static class RouteDTO {
        private Long id;
        private Long companyId;
        private String companyName;
        private String origin;
        private String destination;
        private Shipment.ShippingMode mode;
        private Integer estimatedDays;
        private boolean isActive;
        private LocalDateTime createdAt;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Long id) {
            this.companyId = id;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String n) {
            this.companyName = n;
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

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime t) {
            this.createdAt = t;
        }

        public static RouteDTOBuilder builder() {
            return new RouteDTOBuilder();
        }

        public static class RouteDTOBuilder {
            private RouteDTO d = new RouteDTO();

            public RouteDTOBuilder id(Long id) {
                d.id = id;
                return this;
            }

            public RouteDTOBuilder companyId(Long id) {
                d.companyId = id;
                return this;
            }

            public RouteDTOBuilder companyName(String n) {
                d.companyName = n;
                return this;
            }

            public RouteDTOBuilder origin(String o) {
                d.origin = o;
                return this;
            }

            public RouteDTOBuilder destination(String de) {
                d.destination = de;
                return this;
            }

            public RouteDTOBuilder mode(Shipment.ShippingMode m) {
                d.mode = m;
                return this;
            }

            public RouteDTOBuilder estimatedDays(Integer da) {
                d.estimatedDays = da;
                return this;
            }

            public RouteDTOBuilder isActive(boolean a) {
                d.isActive = a;
                return this;
            }

            public RouteDTOBuilder createdAt(LocalDateTime t) {
                d.createdAt = t;
                return this;
            }

            public RouteDTO build() {
                return d;
            }
        }
    }

    public static class CreateRouteRequest {
        @NotBlank(message = "Origin is required")
        private String origin;
        @NotBlank(message = "Destination is required")
        private String destination;
        @NotNull(message = "Mode is required")
        private Shipment.ShippingMode mode;
        @Positive(message = "Estimated days must be positive")
        private Integer estimatedDays;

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
    }

    public static class PricingDTO {
        private Long id;
        private Long companyId;
        private Long routeId;
        private Shipment.ShippingMode mode;
        private BigDecimal basePrice;
        private BigDecimal pricePerKg;
        private BigDecimal pricePerCbm;
        private String currency;
        private LocalDate validFrom;
        private LocalDate validTo;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Long id) {
            this.companyId = id;
        }

        public Long getRouteId() {
            return routeId;
        }

        public void setRouteId(Long id) {
            this.routeId = id;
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

        public static PricingDTOBuilder builder() {
            return new PricingDTOBuilder();
        }

        public static class PricingDTOBuilder {
            private PricingDTO d = new PricingDTO();

            public PricingDTOBuilder id(Long id) {
                d.id = id;
                return this;
            }

            public PricingDTOBuilder companyId(Long id) {
                d.companyId = id;
                return this;
            }

            public PricingDTOBuilder routeId(Long id) {
                d.routeId = id;
                return this;
            }

            public PricingDTOBuilder mode(Shipment.ShippingMode m) {
                d.mode = m;
                return this;
            }

            public PricingDTOBuilder basePrice(BigDecimal p) {
                d.basePrice = p;
                return this;
            }

            public PricingDTOBuilder pricePerKg(BigDecimal p) {
                d.pricePerKg = p;
                return this;
            }

            public PricingDTOBuilder pricePerCbm(BigDecimal p) {
                d.pricePerCbm = p;
                return this;
            }

            public PricingDTOBuilder currency(String c) {
                d.currency = c;
                return this;
            }

            public PricingDTOBuilder validFrom(LocalDate date) {
                this.d.validFrom = date;
                return this;
            }

            public PricingDTOBuilder validTo(LocalDate date) {
                this.d.validTo = date;
                return this;
            }

            public PricingDTO build() {
                return d;
            }
        }
    }

    public static class CreatePricingRequest {
        private Long routeId;
        @NotNull(message = "Mode is required")
        private Shipment.ShippingMode mode;
        @NotNull(message = "Base price is required")
        @Positive(message = "Base price must be positive")
        private BigDecimal basePrice;
        private BigDecimal pricePerKg;
        private BigDecimal pricePerCbm;
        private String currency;
        private LocalDate validFrom;
        private LocalDate validTo;

        public Long getRouteId() {
            return routeId;
        }

        public void setRouteId(Long id) {
            this.routeId = id;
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
    }

    public static class CalculateRequest {
        @NotBlank(message = "Origin is required")
        private String origin;
        @NotBlank(message = "Destination is required")
        private String destination;
        @NotNull(message = "Mode is required")
        private Shipment.ShippingMode mode;
        private BigDecimal weight;
        private BigDecimal volume;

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

        public BigDecimal getWeight() {
            return weight;
        }

        public void setWeight(BigDecimal w) {
            this.weight = w;
        }

        public BigDecimal getVolume() {
            return volume;
        }

        public void setVolume(BigDecimal v) {
            this.volume = v;
        }
    }

    public static class QuoteResponse {
        private String origin;
        private String destination;
        private Shipment.ShippingMode mode;
        private BigDecimal weight;
        private BigDecimal volume;
        private BigDecimal estimatedPrice;
        private String currency;
        private Integer estimatedDays;
        private Long companyId;
        private String companyName;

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

        public BigDecimal getWeight() {
            return weight;
        }

        public void setWeight(BigDecimal w) {
            this.weight = w;
        }

        public BigDecimal getVolume() {
            return volume;
        }

        public void setVolume(BigDecimal v) {
            this.volume = v;
        }

        public BigDecimal getEstimatedPrice() {
            return estimatedPrice;
        }

        public void setEstimatedPrice(BigDecimal p) {
            this.estimatedPrice = p;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String c) {
            this.currency = c;
        }

        public Integer getEstimatedDays() {
            return estimatedDays;
        }

        public void setEstimatedDays(Integer d) {
            this.estimatedDays = d;
        }

        public Long getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Long id) {
            this.companyId = id;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String n) {
            this.companyName = n;
        }

        public static QuoteResponseBuilder builder() {
            return new QuoteResponseBuilder();
        }

        public static class QuoteResponseBuilder {
            private QuoteResponse r = new QuoteResponse();

            public QuoteResponseBuilder origin(String o) {
                r.origin = o;
                return this;
            }

            public QuoteResponseBuilder destination(String d) {
                r.destination = d;
                return this;
            }

            public QuoteResponseBuilder mode(Shipment.ShippingMode m) {
                r.mode = m;
                return this;
            }

            public QuoteResponseBuilder weight(BigDecimal w) {
                r.weight = w;
                return this;
            }

            public QuoteResponseBuilder volume(BigDecimal v) {
                r.volume = v;
                return this;
            }

            public QuoteResponseBuilder estimatedPrice(BigDecimal p) {
                r.estimatedPrice = p;
                return this;
            }

            public QuoteResponseBuilder currency(String c) {
                r.currency = c;
                return this;
            }

            public QuoteResponseBuilder estimatedDays(Integer d) {
                r.estimatedDays = d;
                return this;
            }

            public QuoteResponseBuilder companyId(Long id) {
                r.companyId = id;
                return this;
            }

            public QuoteResponseBuilder companyName(String n) {
                r.companyName = n;
                return this;
            }

            public QuoteResponse build() {
                return r;
            }
        }
    }
}
