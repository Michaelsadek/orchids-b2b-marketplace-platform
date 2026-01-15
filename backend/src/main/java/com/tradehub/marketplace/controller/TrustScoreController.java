package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.TrustDTO;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.security.CurrentUser;
import com.tradehub.marketplace.service.TrustScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trust")
@RequiredArgsConstructor
public class TrustScoreController {
    
    private final TrustScoreService trustScoreService;
    
    @GetMapping("/company/{companyId}")
    public ResponseEntity<TrustDTO.TrustScoreDTO> getTrustScore(@PathVariable Long companyId) {
        return ResponseEntity.ok(trustScoreService.getTrustScore(companyId));
    }
    
    @GetMapping("/company/{companyId}/summary")
    public ResponseEntity<TrustDTO.TrustScoreSummary> getTrustScoreSummary(@PathVariable Long companyId) {
        return ResponseEntity.ok(trustScoreService.getTrustScoreSummary(companyId));
    }
    
    @PostMapping("/company/{companyId}/recalculate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrustDTO.TrustScoreDTO> recalculateTrustScore(@PathVariable Long companyId) {
        return ResponseEntity.ok(trustScoreService.recalculateTrustScore(companyId));
    }
    
    @PostMapping("/admin/override")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrustDTO.TrustScoreDTO> adminOverrideScore(
            @Valid @RequestBody TrustDTO.AdminOverrideRequest request,
            @CurrentUser User admin) {
        return ResponseEntity.ok(trustScoreService.adminOverrideScore(request, admin));
    }
    
    @DeleteMapping("/admin/override/{companyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrustDTO.TrustScoreDTO> removeAdminOverride(@PathVariable Long companyId) {
        return ResponseEntity.ok(trustScoreService.removeAdminOverride(companyId));
    }
    
    @GetMapping("/company/{companyId}/badges")
    public ResponseEntity<List<TrustDTO.BadgeDTO>> getCompanyBadges(@PathVariable Long companyId) {
        return ResponseEntity.ok(trustScoreService.getCompanyBadges(companyId));
    }
    
    @PostMapping("/badges/award")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrustDTO.BadgeDTO> awardBadge(
            @Valid @RequestBody TrustDTO.AwardBadgeRequest request,
            @CurrentUser User admin) {
        return ResponseEntity.ok(trustScoreService.awardBadge(request, admin));
    }
    
    @DeleteMapping("/badges/{badgeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> revokeBadge(@PathVariable Long badgeId) {
        trustScoreService.revokeBadge(badgeId);
        return ResponseEntity.noContent().build();
    }
}
