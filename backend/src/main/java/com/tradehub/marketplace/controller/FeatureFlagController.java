package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.config.FeatureFlagConfig;
import com.tradehub.marketplace.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Feature Flag Admin Controller
 * 
 * Provides runtime control over feature flags and kill switch
 * ADMIN-ONLY access for operational control
 */
@RestController
@RequestMapping("/api/admin/feature-flags")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Feature Flags", description = "Runtime feature toggle management")
@SuppressWarnings("null")
public class FeatureFlagController {

    private final FeatureFlagConfig featureFlagConfig;

    public FeatureFlagController(FeatureFlagConfig featureFlagConfig) {
        this.featureFlagConfig = featureFlagConfig;
    }

    /**
     * Get all feature flags status
     */
    @GetMapping
    @Operation(summary = "Get all feature flags")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> getAllFeatureFlags() {
        Map<String, Boolean> flags = featureFlagConfig.getAllFeatureFlags();

        return ResponseEntity.ok(ApiResponse.<Map<String, Boolean>>builder()
                .success(true)
                .message("Feature flags retrieved successfully")
                .data(flags)
                .timestamp(LocalDateTime.now())
                .build());
    }

    /**
     * Toggle a specific feature
     */
    @PostMapping("/toggle")
    @Operation(summary = "Toggle a feature flag")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleFeature(
            @RequestParam String featureName,
            @RequestParam boolean enabled) {

        if (enabled) {
            featureFlagConfig.enableFeature(featureName);
        } else {
            featureFlagConfig.disableFeature(featureName);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("feature", featureName);
        response.put("enabled", enabled);
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Feature flag updated successfully")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build());
    }

    /**
     * EMERGENCY: Activate global kill switch
     * Disables ALL platform features
     */
    @PostMapping("/kill-switch/activate")
    @Operation(summary = "EMERGENCY: Activate global kill switch")
    public ResponseEntity<ApiResponse<Map<String, Object>>> activateKillSwitch(
            @RequestParam String reason) {

        featureFlagConfig.activateKillSwitch();

        Map<String, Object> response = new HashMap<>();
        response.put("killSwitchActive", true);
        response.put("reason", reason);
        response.put("timestamp", LocalDateTime.now());
        response.put("warning", "ALL PLATFORM FEATURES DISABLED");

        // Log critical event
        org.slf4j.LoggerFactory.getLogger(FeatureFlagController.class)
                .error("KILL SWITCH ACTIVATED - Reason: {}", reason);

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("KILL SWITCH ACTIVATED - All features disabled")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build());
    }

    /**
     * Deactivate global kill switch
     */
    @PostMapping("/kill-switch/deactivate")
    @Operation(summary = "Deactivate global kill switch")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deactivateKillSwitch() {

        featureFlagConfig.deactivateKillSwitch();

        Map<String, Object> response = new HashMap<>();
        response.put("killSwitchActive", false);
        response.put("timestamp", LocalDateTime.now());
        response.put("message", "Platform features restored");

        // Log critical event
        org.slf4j.LoggerFactory.getLogger(FeatureFlagController.class)
                .warn("KILL SWITCH DEACTIVATED - Platform features restored");

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Kill switch deactivated - Features restored")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build());
    }

    /**
     * Check kill switch status
     */
    @GetMapping("/kill-switch/status")
    @Operation(summary = "Check kill switch status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getKillSwitchStatus() {

        boolean isActive = featureFlagConfig.isKillSwitchActive();

        Map<String, Object> response = new HashMap<>();
        response.put("killSwitchActive", isActive);
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Kill switch status retrieved")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build());
    }

    /**
     * Bulk update feature flags
     */
    @PostMapping("/bulk-update")
    @Operation(summary = "Bulk update feature flags")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> bulkUpdateFeatures(
            @RequestBody Map<String, Boolean> features) {

        features.forEach((feature, enabled) -> {
            if (enabled) {
                featureFlagConfig.enableFeature(feature);
            } else {
                featureFlagConfig.disableFeature(feature);
            }
        });

        Map<String, Boolean> updatedFlags = featureFlagConfig.getAllFeatureFlags();

        return ResponseEntity.ok(ApiResponse.<Map<String, Boolean>>builder()
                .success(true)
                .message("Feature flags updated successfully")
                .data(updatedFlags)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
