package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.TranslationDTO;
import com.tradehub.marketplace.service.TranslationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/translation")
@RequiredArgsConstructor
public class TranslationController {
    
    private final TranslationService translationService;
    
    @PostMapping("/translate")
    public ResponseEntity<TranslationDTO.TranslateResponse> translate(
            @RequestBody TranslationDTO.TranslateRequest request) {
        return ResponseEntity.ok(translationService.translate(request));
    }
    
    @PostMapping("/rfq")
    public ResponseEntity<TranslationDTO.TranslatedRFQResponse> translateRFQ(
            @RequestBody TranslationDTO.TranslateRFQRequest request) {
        // In a real implementation, you would fetch the RFQ details
        // For now, return a placeholder
        return ResponseEntity.ok(TranslationDTO.TranslatedRFQResponse.builder()
            .rfqId(request.getRfqId())
            .targetLanguage(request.getTargetLanguage())
            .build());
    }
    
    @GetMapping("/languages")
    public ResponseEntity<List<TranslationDTO.SupportedLanguage>> getSupportedLanguages() {
        return ResponseEntity.ok(translationService.getSupportedLanguages());
    }
}
