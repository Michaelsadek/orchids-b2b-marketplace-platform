package com.teleport.marketplace.dto;

import lombok.*;

public class TranslationDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TranslateRequest {
        private String text;
        private String sourceLanguage;
        private String targetLanguage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TranslateResponse {
        private String originalText;
        private String translatedText;
        private String sourceLanguage;
        private String targetLanguage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TranslateRFQRequest {
        private Long rfqId;
        private String targetLanguage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TranslatedRFQResponse {
        private Long rfqId;
        private String originalTitle;
        private String translatedTitle;
        private String originalDescription;
        private String translatedDescription;
        private String targetLanguage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TranslateMessageRequest {
        private Long messageId;
        private String targetLanguage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TranslatedMessageResponse {
        private Long messageId;
        private String originalContent;
        private String translatedContent;
        private String sourceLanguage;
        private String targetLanguage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SupportedLanguage {
        private String code;
        private String name;
        private String nativeName;
        private Boolean isRtl;
    }
}
