package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.RFQ;
import com.teleport.marketplace.entity.RFQBid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * SECURITY HARDENED DTOs for RFQ operations.
 * All inputs are validated with strict constraints.
 */
public class RFQDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {

        @NotBlank(message = "Title is required")
        @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
        @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_.,!?()&'\"]+$", message = "Title contains invalid characters")
        private String title;

        @Size(max = 5000, message = "Description cannot exceed 5000 characters")
        private String description;

        @NotBlank(message = "Product category is required")
        @Size(max = 100, message = "Product category cannot exceed 100 characters")
        @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_/]+$", message = "Category contains invalid characters")
        private String productCategory;

        @Positive(message = "Quantity must be positive")
        @Max(value = 999999999, message = "Quantity exceeds maximum allowed")
        private Integer quantity;

        @Size(max = 20, message = "Unit cannot exceed 20 characters")
        @Pattern(regexp = "^[a-zA-Z0-9\\s]+$", message = "Unit contains invalid characters")
        private String unit;

        @DecimalMin(value = "0.01", message = "Target price must be at least 0.01")
        @DecimalMax(value = "999999999.99", message = "Target price exceeds maximum allowed")
        @Digits(integer = 12, fraction = 2, message = "Invalid price format")
        private BigDecimal targetPrice;

        @Size(min = 3, max = 3, message = "Currency must be 3 characters (ISO code)")
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be valid ISO code (e.g., USD, EUR)")
        private String currency;

        @NotBlank(message = "Destination country is required")
        @Size(min = 2, max = 100, message = "Country must be between 2 and 100 characters")
        @Pattern(regexp = "^[a-zA-Z\\s\\-]+$", message = "Country contains invalid characters")
        private String destinationCountry;

        @FutureOrPresent(message = "Delivery date cannot be in the past")
        private LocalDate deliveryDate;

        @Future(message = "Closing date must be in the future")
        private LocalDate closingDate;

        @Size(max = 10, message = "Cannot specify more than 10 target exporters")
        private List<Long> targetExporterIds;

        @Size(max = 1000, message = "Requirements cannot exceed 1000 characters")
        private String specialRequirements;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {

        @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
        @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_.,!?()&'\"]*$", message = "Title contains invalid characters")
        private String title;

        @Size(max = 5000, message = "Description cannot exceed 5000 characters")
        private String description;

        @Size(max = 100, message = "Product category cannot exceed 100 characters")
        @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_/]*$", message = "Category contains invalid characters")
        private String productCategory;

        @Positive(message = "Quantity must be positive")
        @Max(value = 999999999, message = "Quantity exceeds maximum allowed")
        private Integer quantity;

        @Size(max = 20, message = "Unit cannot exceed 20 characters")
        private String unit;

        @DecimalMin(value = "0.01", message = "Target price must be at least 0.01")
        @DecimalMax(value = "999999999.99", message = "Target price exceeds maximum allowed")
        @Digits(integer = 12, fraction = 2, message = "Invalid price format")
        private BigDecimal targetPrice;

        @Size(min = 3, max = 3, message = "Currency must be 3 characters")
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be valid ISO code")
        private String currency;

        @Size(max = 100, message = "Country cannot exceed 100 characters")
        @Pattern(regexp = "^[a-zA-Z\\s\\-]*$", message = "Country contains invalid characters")
        private String destinationCountry;

        @FutureOrPresent(message = "Delivery date cannot be in the past")
        private LocalDate deliveryDate;

        @FutureOrPresent(message = "Closing date cannot be in the past")
        private LocalDate closingDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateBidRequest {

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
        @DecimalMax(value = "999999999.99", message = "Price exceeds maximum allowed")
        @Digits(integer = 12, fraction = 2, message = "Invalid price format")
        private BigDecimal price;

        @Size(min = 3, max = 3, message = "Currency must be 3 characters")
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be valid ISO code")
        private String currency;

        @Size(max = 100, message = "Delivery time cannot exceed 100 characters")
        @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_]+$", message = "Delivery time contains invalid characters")
        private String deliveryTime;

        @Future(message = "Valid until date must be in the future")
        private LocalDate validUntil;

        @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
        private String notes;

        @Size(max = 5, message = "Cannot attach more than 5 documents")
        private List<Long> attachmentIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidDTO {
        private Long id;
        private Long rfqId;
        private Long exporterId;
        private String exporterName;
        private String companyName;
        private BigDecimal price;
        private String currency;
        private String deliveryTime;
        private LocalDate validUntil;
        private String notes;
        private RFQBid.BidStatus status;
        private LocalDateTime createdAt;
    }

    // Main response DTO
    // Main response DTO
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RFQResponse {
        private Long id;
        private Long importerId;
        private String importerName;
        private String title;
        private String description;
        private String productCategory;
        private Integer quantity;
        private String unit;
        private BigDecimal targetPrice;
        private String currency;
        private String destinationCountry;
        private LocalDate deliveryDate;
        private RFQ.RfqStatus status;
        private LocalDate closingDate;
        private Integer bidsCount;
        private LocalDateTime createdAt;
        private List<BidDTO> bids;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchRequest {
        @Size(max = 200, message = "Query cannot exceed 200 characters")
        private String query;

        private RFQ.RfqStatus status;

        @Size(max = 100, message = "Category cannot exceed 100 characters")
        private String category;

        @Size(max = 100, message = "Country cannot exceed 100 characters")
        private String destination;

        @Min(value = 0, message = "Page must be non-negative")
        private int page;

        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 100, message = "Size cannot exceed 100")
        private int size;
    }

    // Alias for backward compatibility (flattened fields in main class)
    private Long id;
    private Long importerId;
    private String importerName;
    private String title;
    private String description;
    private String productCategory;
    private Integer quantity;
    private String unit;
    private BigDecimal targetPrice;
    private String currency;
    private String destinationCountry;
    private LocalDate deliveryDate;
    private RFQ.RfqStatus status;
    private LocalDate closingDate;
    private Integer bidsCount;
    private LocalDateTime createdAt;

    // Default constructor for the outer class
    public RFQDTO() {
    }

    @Builder(builderMethodName = "flatBuilder")
    public RFQDTO(Long id, Long importerId, String importerName, String title, String description,
            String productCategory, Integer quantity, String unit, BigDecimal targetPrice,
            String currency, String destinationCountry, LocalDate deliveryDate,
            RFQ.RfqStatus status, LocalDate closingDate, Integer bidsCount, LocalDateTime createdAt) {
        this.id = id;
        this.importerId = importerId;
        this.importerName = importerName;
        this.title = title;
        this.description = description;
        this.productCategory = productCategory;
        this.quantity = quantity;
        this.unit = unit;
        this.targetPrice = targetPrice;
        this.currency = currency;
        this.destinationCountry = destinationCountry;
        this.deliveryDate = deliveryDate;
        this.status = status;
        this.closingDate = closingDate;
        this.bidsCount = bidsCount;
        this.createdAt = createdAt;
    }

    // Getters and setters for flattened fields
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getImporterId() {
        return importerId;
    }

    public void setImporterId(Long importerId) {
        this.importerId = importerId;
    }

    public String getImporterName() {
        return importerName;
    }

    public void setImporterName(String importerName) {
        this.importerName = importerName;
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

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(BigDecimal targetPrice) {
        this.targetPrice = targetPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDestinationCountry() {
        return destinationCountry;
    }

    public void setDestinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public RFQ.RfqStatus getStatus() {
        return status;
    }

    public void setStatus(RFQ.RfqStatus status) {
        this.status = status;
    }

    public LocalDate getClosingDate() {
        return closingDate;
    }

    public void setClosingDate(LocalDate closingDate) {
        this.closingDate = closingDate;
    }

    public Integer getBidsCount() {
        return bidsCount;
    }

    public void setBidsCount(Integer bidsCount) {
        this.bidsCount = bidsCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
