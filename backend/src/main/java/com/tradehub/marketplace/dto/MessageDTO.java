package com.tradehub.marketplace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class MessageDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ConversationDTO {
        private Long id;
        private List<ParticipantDTO> participants;
        private String lastMessage;
        private LocalDateTime lastMessageAt;
        private String relatedTo;
        private Long relatedId;
        private long unreadCount;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ParticipantDTO {
        private Long id;
        private String name;
        private String avatar;
        private String companyName;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MessageResponse {
        private Long id;
        private Long conversationId;
        private Long senderId;
        private String senderName;
        private String senderAvatar;
        private String content;
        private List<String> attachments;
        private LocalDateTime readAt;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SendMessageRequest {
        @NotBlank(message = "Content is required")
        private String content;
        
        private List<String> attachments;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateConversationRequest {
        private List<Long> participantIds;
        private String relatedTo;
        private Long relatedId;
    }
}
