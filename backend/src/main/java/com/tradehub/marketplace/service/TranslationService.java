package com.tradehub.marketplace.service;

import com.tradehub.marketplace.dto.TranslationDTO;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TranslationService {
    
    // Placeholder translation service - in production, this would integrate with a real translation API
    private static final Map<String, Map<String, String>> TRANSLATIONS = new HashMap<>();
    
    static {
        // Sample English to Arabic translations for common trade terms
        Map<String, String> enToAr = new HashMap<>();
        enToAr.put("hello", "مرحبا");
        enToAr.put("product", "منتج");
        enToAr.put("price", "سعر");
        enToAr.put("quantity", "كمية");
        enToAr.put("shipping", "شحن");
        enToAr.put("import", "استيراد");
        enToAr.put("export", "تصدير");
        enToAr.put("quotation", "عرض سعر");
        enToAr.put("order", "طلب");
        enToAr.put("delivery", "توصيل");
        TRANSLATIONS.put("en_ar", enToAr);
        
        // Arabic to English
        Map<String, String> arToEn = new HashMap<>();
        enToAr.forEach((k, v) -> arToEn.put(v, k));
        TRANSLATIONS.put("ar_en", arToEn);
    }
    
    public TranslationDTO.TranslateResponse translate(TranslationDTO.TranslateRequest request) {
        String sourceLanguage = request.getSourceLanguage() != null ? request.getSourceLanguage() : detectLanguage(request.getText());
        String targetLanguage = request.getTargetLanguage();
        
        String translatedText = performTranslation(request.getText(), sourceLanguage, targetLanguage);
        
        return TranslationDTO.TranslateResponse.builder()
            .originalText(request.getText())
            .translatedText(translatedText)
            .sourceLanguage(sourceLanguage)
            .targetLanguage(targetLanguage)
            .build();
    }
    
    public TranslationDTO.TranslatedRFQResponse translateRFQ(Long rfqId, String title, String description, String targetLanguage) {
        String sourceLanguage = detectLanguage(title);
        
        String translatedTitle = performTranslation(title, sourceLanguage, targetLanguage);
        String translatedDescription = performTranslation(description, sourceLanguage, targetLanguage);
        
        return TranslationDTO.TranslatedRFQResponse.builder()
            .rfqId(rfqId)
            .originalTitle(title)
            .translatedTitle(translatedTitle)
            .originalDescription(description)
            .translatedDescription(translatedDescription)
            .targetLanguage(targetLanguage)
            .build();
    }
    
    public TranslationDTO.TranslatedMessageResponse translateMessage(Long messageId, String content, String targetLanguage) {
        String sourceLanguage = detectLanguage(content);
        String translatedContent = performTranslation(content, sourceLanguage, targetLanguage);
        
        return TranslationDTO.TranslatedMessageResponse.builder()
            .messageId(messageId)
            .originalContent(content)
            .translatedContent(translatedContent)
            .sourceLanguage(sourceLanguage)
            .targetLanguage(targetLanguage)
            .build();
    }
    
    public List<TranslationDTO.SupportedLanguage> getSupportedLanguages() {
        return Arrays.asList(
            TranslationDTO.SupportedLanguage.builder()
                .code("en")
                .name("English")
                .nativeName("English")
                .isRtl(false)
                .build(),
            TranslationDTO.SupportedLanguage.builder()
                .code("ar")
                .name("Arabic")
                .nativeName("العربية")
                .isRtl(true)
                .build()
        );
    }
    
    private String detectLanguage(String text) {
        // Simple language detection based on character sets
        if (text == null || text.isEmpty()) {
            return "en";
        }
        
        // Check for Arabic characters
        for (char c : text.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.ARABIC) {
                return "ar";
            }
        }
        
        return "en";
    }
    
    private String performTranslation(String text, String sourceLanguage, String targetLanguage) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        if (sourceLanguage.equals(targetLanguage)) {
            return text;
        }
        
        // In production, this would call a real translation API (Google Translate, DeepL, etc.)
        // For now, we'll use a simple word-by-word translation for known words
        
        String key = sourceLanguage + "_" + targetLanguage;
        Map<String, String> translations = TRANSLATIONS.get(key);
        
        if (translations == null) {
            // Return placeholder indicating translation would be done by external service
            return "[Translated from " + sourceLanguage + " to " + targetLanguage + "]: " + text;
        }
        
        // Simple word replacement translation (for demonstration)
        String result = text.toLowerCase();
        for (Map.Entry<String, String> entry : translations.entrySet()) {
            result = result.replace(entry.getKey(), entry.getValue());
        }
        
        return result.equals(text.toLowerCase()) 
            ? "[Translated from " + sourceLanguage + " to " + targetLanguage + "]: " + text 
            : result;
    }
}
