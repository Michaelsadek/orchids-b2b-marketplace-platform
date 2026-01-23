package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.service.ShipmentMilestoneService;
import com.teleport.marketplace.service.ShipmentMilestoneService.MilestoneProgress;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Shipment Milestone Controller
 * 
 * Manages shipment progress tracking and escrow release.
 * Implements ICC Incoterms 2020 milestone tracking.
 */
@RestController
@RequestMapping("/api/shipments/{shipmentId}/milestones")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Shipment Milestones", description = "Shipment progress and escrow release endpoints")
public class ShipmentMilestoneController {

    private final ShipmentMilestoneService milestoneService;

    // ============================================================
    // MILESTONE PROGRESS
    // ============================================================

    @GetMapping
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessShipment(authentication, #shipmentId)")
    @Operation(summary = "Get milestone progress for a shipment")
    public ResponseEntity<ApiResponse<MilestoneProgress>> getMilestoneProgress(
            @PathVariable Long shipmentId) {

        MilestoneProgress progress = milestoneService.getMilestoneProgress(shipmentId);
        return ResponseEntity.ok(ApiResponse.success(progress));
    }

    @GetMapping("/next")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessShipment(authentication, #shipmentId)")
    @Operation(summary = "Get next pending milestone")
    public ResponseEntity<ApiResponse<ShipmentMilestone>> getNextPendingMilestone(
            @PathVariable Long shipmentId) {

        Optional<ShipmentMilestone> milestone = milestoneService.getNextPendingMilestone(shipmentId);
        return milestone
                .map(m -> ResponseEntity.ok(ApiResponse.success(m)))
                .orElse(ResponseEntity.ok(ApiResponse.success(null)));
    }

    // ============================================================
    // MILESTONE COMPLETION
    // ============================================================

    @PostMapping("/{milestoneId}/complete")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessShipment(authentication, #shipmentId)")
    @Operation(summary = "Complete a milestone with proof documentation")
    public ResponseEntity<ApiResponse<ShipmentMilestone>> completeMilestone(
            @PathVariable Long shipmentId,
            @PathVariable Long milestoneId,
            @Valid @RequestBody MilestoneCompletionRequest request,
            @AuthenticationPrincipal User user) {

        // Would load proof document from request.proofDocumentId if provided
        ShipmentMilestone milestone = milestoneService.completeMilestone(
                milestoneId,
                null, // proofDocument
                request.notes(),
                user);

        return ResponseEntity.ok(ApiResponse.success(milestone));
    }

    @PostMapping("/{milestoneId}/skip")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Skip a milestone")
    public ResponseEntity<ApiResponse<ShipmentMilestone>> skipMilestone(
            @PathVariable Long shipmentId,
            @PathVariable Long milestoneId,
            @Valid @RequestBody MilestoneSkipRequest request,
            @AuthenticationPrincipal User admin) {

        ShipmentMilestone milestone = milestoneService.skipMilestone(milestoneId, request.reason(), admin);
        return ResponseEntity.ok(ApiResponse.success(milestone));
    }

    // ============================================================
    // ESCROW RELEASE
    // ============================================================

    @PostMapping("/{milestoneId}/escrow/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Approve escrow release for a milestone")
    public ResponseEntity<ApiResponse<ShipmentMilestone>> approveEscrowRelease(
            @PathVariable Long shipmentId,
            @PathVariable Long milestoneId,
            @AuthenticationPrincipal User admin) {

        ShipmentMilestone milestone = milestoneService.approveEscrowRelease(milestoneId, admin);
        return ResponseEntity.ok(ApiResponse.success(milestone));
    }

    @PostMapping("/{milestoneId}/escrow/override")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Initiate escrow override (requires dual control)")
    public ResponseEntity<ApiResponse<DualControlApproval>> initiateEscrowOverride(
            @PathVariable Long shipmentId,
            @PathVariable Long milestoneId,
            @Valid @RequestBody EscrowOverrideRequest request,
            @AuthenticationPrincipal User admin) {

        DualControlApproval approval = milestoneService.initiateEscrowOverride(
                milestoneId,
                request.overridePercentage(),
                request.reason(),
                admin);

        return ResponseEntity.ok(ApiResponse.success(approval));
    }

    @PostMapping("/escrow/override/{approvalId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Complete dual control approval for escrow override")
    public ResponseEntity<ApiResponse<ShipmentMilestone>> completeEscrowOverride(
            @PathVariable Long shipmentId,
            @PathVariable Long approvalId,
            @Valid @RequestBody DualControlApprovalRequest request,
            @AuthenticationPrincipal User admin) {

        ShipmentMilestone milestone = milestoneService.completeEscrowOverride(approvalId, admin, request.notes());
        return ResponseEntity.ok(ApiResponse.success(milestone));
    }

    // ============================================================
    // REQUEST DTOs
    // ============================================================

    public record MilestoneCompletionRequest(
            Long proofDocumentId,
            String notes) {
    }

    public record MilestoneSkipRequest(
            @NotNull String reason) {
    }

    public record EscrowOverrideRequest(
            @NotNull BigDecimal overridePercentage,
            @NotNull String reason) {
    }

    public record DualControlApprovalRequest(
            String notes) {
    }
}
