package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.Dispute;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class DisputeDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DisputeResponse {
        private Long id;
        private Long openedById;
        private String openedByName;
        private Long againstCompanyId;
        private String againstCompanyName;
        private Dispute.RelatedToType relatedTo;
        private Long relatedId;
        private Dispute.DisputeType disputeType;
        private String title;
        private String description;
        private Dispute.DisputeStatus status;
        private Dispute.DisputeResolution resolution;
        private String resolutionNotes;
        private Long resolvedById;
        private String resolvedByName;
        private LocalDateTime resolvedAt;
        private List<DisputeMessageDTO> messages;
        private List<DisputeFileDTO> files;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateDisputeRequest {
        @NotNull(message = "Company ID is required")
        private Long againstCompanyId;
        
        @NotNull(message = "Related to type is required")
        private Dispute.RelatedToType relatedTo;
        
        private Long relatedId;
        
        @NotNull(message = "Dispute type is required")
        private Dispute.DisputeType disputeType;
        
        @NotBlank(message = "Title is required")
        private String title;
        
        @NotBlank(message = "Description is required")
        private String description;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateDisputeStatusRequest {
        @NotNull(message = "Status is required")
        private Dispute.DisputeStatus status;
        
        private String notes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ResolveDisputeRequest {
        @NotNull(message = "Resolution is required")
        private Dispute.DisputeResolution resolution;
        
        private String resolutionNotes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DisputeMessageDTO {
        private Long id;
        private Long disputeId;
        private Long senderId;
        private String senderName;
        private String content;
        private Boolean isAdminMessage;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SendDisputeMessageRequest {
        @NotBlank(message = "Message content is required")
        private String content;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DisputeFileDTO {
        private Long id;
        private Long disputeId;
        private Long uploadedById;
        private String uploadedByName;
        private String fileName;
        private String fileUrl;
        private String fileType;
        private Long fileSize;
        private String description;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UploadDisputeFileRequest {
        @NotBlank(message = "File name is required")
        private String fileName;
        
        @NotBlank(message = "File URL is required")
        private String fileUrl;
        
        private String fileType;
        private Long fileSize;
        private String description;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DisputeSummary {
        private Long totalDisputes;
        private Long openDisputes;
        private Long resolvedDisputes;
        private Long escalatedDisputes;
        private Double averageResolutionDays;
    }
}
