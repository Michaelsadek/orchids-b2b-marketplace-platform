package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.entity.FraudFlag;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.FraudFlagRepository;
import com.teleport.marketplace.repository.UserRepository;
import com.teleport.marketplace.service.FraudRiskScoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/fraud")
@RequiredArgsConstructor
@Tag(name = "Fraud Admin", description = "Admin endpoints for fraud detection and risk management")
@PreAuthorize("hasRole('ADMIN') or hasRole('COMPLIANCE_OFFICER')")
public class FraudController {

    private final FraudRiskScoringService fraudRiskService;
    private final FraudFlagRepository fraudFlagRepository;
    private final UserRepository userRepository;

    @Operation(summary = "Get risk profile for a user")
    @GetMapping("/users/{userId}/risk")
    public ResponseEntity<ApiResponse<UserRiskProfile>> getUserRiskProfile(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int score = fraudRiskService.calculateRiskScore(user, null, null);
        List<FraudFlag> activeFlags = fraudFlagRepository.findAllByUser(user).stream()
                .filter(f -> !f.getIsResolved())
                .toList();

        return ResponseEntity.ok(ApiResponse.success(UserRiskProfile.builder()
                .userId(userId)
                .riskScore(score)
                .riskStatus(getRiskStatus(score))
                .activeFlags(activeFlags)
                .build()));
    }

    @Operation(summary = "Manually flag a user")
    @PostMapping("/users/{userId}/flag")
    public ResponseEntity<ApiResponse<Void>> flagUser(
            @PathVariable Long userId,
            @RequestBody FlagUserRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        fraudRiskService.flagUser(user, request.getSeverity(), request.getReason(), request.getDescription());

        return ResponseEntity.ok(ApiResponse.success("User flagged successfully"));
    }

    @Operation(summary = "Get recent fraud alerts")
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<Page<FraudFlag>>> getRecentAlerts(Pageable pageable) {
        // Assuming we want all unresolved flags or recently created ones
        // For simplicity, returning all unresolved
        return ResponseEntity.ok(ApiResponse.success(fraudFlagRepository.findByIsResolvedFalse(pageable)));
    }

    @Operation(summary = "Resolve a fraud flag")
    @PostMapping("/flags/{flagId}/resolve")
    public ResponseEntity<ApiResponse<Void>> resolveFlag(@PathVariable Long flagId,
            @RequestParam String resolutionNote) {
        FraudFlag flag = fraudFlagRepository.findById(flagId)
                .orElseThrow(() -> new RuntimeException("Flag not found"));

        flag.setIsResolved(true);
        // We might want to store resolution note, but entity might not have it.
        // Assuming simple resolution for now.
        fraudFlagRepository.save(flag);

        return ResponseEntity.ok(ApiResponse.success("Flag resolved"));
    }

    private String getRiskStatus(int score) {
        if (score >= 80)
            return "CRITICAL";
        if (score >= 60)
            return "HIGH";
        if (score >= 40)
            return "MEDIUM";
        return "LOW";
    }

    @Data
    @Builder
    public static class UserRiskProfile {
        private Long userId;
        private int riskScore;
        private String riskStatus;
        private List<FraudFlag> activeFlags;
    }

    @Data
    public static class FlagUserRequest {
        private FraudFlag.Severity severity;
        private String reason;
        private String description;
    }
}
