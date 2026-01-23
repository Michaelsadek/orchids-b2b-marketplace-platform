package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.RecommendationDTO;
import com.teleport.marketplace.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    
    private final RecommendationService recommendationService;
    
    @PostMapping
    public ResponseEntity<RecommendationDTO.RecommendationResponse> getRecommendations(
            @RequestBody RecommendationDTO.RecommendationRequest request) {
        return ResponseEntity.ok(recommendationService.getRecommendations(request));
    }
    
    @PostMapping("/exporters")
    public ResponseEntity<List<RecommendationDTO.ExporterRecommendation>> getExporterRecommendations(
            @RequestBody RecommendationDTO.RecommendationRequest request) {
        return ResponseEntity.ok(recommendationService.recommendExporters(request));
    }
    
    @PostMapping("/shipping")
    public ResponseEntity<List<RecommendationDTO.ShippingRecommendation>> getShippingRecommendations(
            @RequestBody RecommendationDTO.RecommendationRequest request) {
        return ResponseEntity.ok(recommendationService.recommendShippingCompanies(request));
    }
    
    @PostMapping("/products")
    public ResponseEntity<List<RecommendationDTO.ProductRecommendation>> getProductRecommendations(
            @RequestBody RecommendationDTO.RecommendationRequest request) {
        return ResponseEntity.ok(recommendationService.recommendProducts(request));
    }
}
