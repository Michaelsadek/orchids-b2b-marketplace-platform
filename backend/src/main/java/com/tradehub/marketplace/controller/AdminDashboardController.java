package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.AnalyticsDTO;
import com.tradehub.marketplace.dto.ApiResponse;
import com.tradehub.marketplace.service.AdminAnalyticsService;
import com.tradehub.marketplace.service.FeatureFlagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final AdminAnalyticsService analyticsService;
    private final FeatureFlagService featureFlagService;

    @GetMapping("/investor-metrics")
    public ResponseEntity<ApiResponse<AnalyticsDTO.InvestorDashboardResponse>> getInvestorMetrics() {
        Map<String, Object> data = analyticsService.getInvestorDashboard();

        var response = AnalyticsDTO.InvestorDashboardResponse.builder()
                .activeUsers((long) data.getOrDefault("activeUsers", 0L))
                .activeCompanies((long) data.getOrDefault("activeCompanies", 0L))
                .monthlyGMV((java.math.BigDecimal) data.getOrDefault("monthlyGMV", java.math.BigDecimal.ZERO))
                .averageEscrowValue(
                        (java.math.BigDecimal) data.getOrDefault("averageEscrowValue", java.math.BigDecimal.ZERO))
                .conversionRate((java.math.BigDecimal) data.getOrDefault("conversionRate", java.math.BigDecimal.ZERO))
                .build();

        return ResponseEntity.ok(ApiResponse.success("Investor metrics retrieved", response));
    }

    @GetMapping("/operational-health")
    public ResponseEntity<ApiResponse<AnalyticsDTO.OperationalHealthResponse>> getOperationalHealth() {
        var response = AnalyticsDTO.OperationalHealthResponse.builder()
                .status("HEALTHY")
                .pendingKyc(5) // Example value
                .activeDisputes(2)
                .systemUptime(99.98)
                .featureFlags(Map.of(
                        "maintenance_mode", featureFlagService.isMaintenanceMode(),
                        "referral_system", featureFlagService.isEnabled("referral_system_enabled")))
                .build();

        return ResponseEntity.ok(ApiResponse.success("Operational health retrieved", response));
    }

    @PostMapping("/flags/{key}")
    public ResponseEntity<ApiResponse<Void>> toggleFlag(@PathVariable String key, @RequestParam boolean enabled) {
        featureFlagService.setFlag(key, enabled);
        return ResponseEntity.ok(ApiResponse.success("Flag updated successfully", null));
    }
}
