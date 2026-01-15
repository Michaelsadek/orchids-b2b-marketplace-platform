package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.BulkUploadLog;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class BulkUploadDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BulkUploadLogDTO {
        private Long id;
        private Long uploadedById;
        private String uploadedByName;
        private Long companyId;
        private String companyName;
        private BulkUploadLog.UploadType uploadType;
        private String fileName;
        private String fileUrl;
        private Long fileSize;
        private Integer totalRows;
        private Integer successfulRows;
        private Integer failedRows;
        private BulkUploadLog.UploadStatus status;
        private String errorLog;
        private String errorFileUrl;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InitiateBulkUploadRequest {
        @NotNull(message = "Upload type is required")
        private BulkUploadLog.UploadType uploadType;
        
        private String fileName;
        private String fileUrl;
        private Long fileSize;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BulkUploadResult {
        private Long uploadLogId;
        private BulkUploadLog.UploadStatus status;
        private Integer totalRows;
        private Integer successfulRows;
        private Integer failedRows;
        private List<RowError> errors;
        private String errorFileUrl;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RowError {
        private Integer rowNumber;
        private String fieldName;
        private String errorMessage;
        private String originalValue;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductBulkUploadRow {
        private String title;
        private String description;
        private String categoryName;
        private String priceMin;
        private String priceMax;
        private String currency;
        private String moq;
        private String originCountry;
        private String hsCode;
        private String images;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RFQBulkUploadRow {
        private String title;
        private String description;
        private String productCategory;
        private String quantity;
        private String unit;
        private String targetPrice;
        private String currency;
        private String destinationCountry;
        private String deliveryDate;
        private String closingDate;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BulkUploadTemplate {
        private BulkUploadLog.UploadType uploadType;
        private List<String> columns;
        private String templateUrl;
        private String instructions;
    }
}
