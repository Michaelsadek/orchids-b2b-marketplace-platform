package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.ApiResponse;
import com.tradehub.marketplace.dto.KybDTO.*;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.service.KybVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kyb")
@RequiredArgsConstructor
public class KybController {

    private final KybVerificationService kybService;

    @PostMapping("/initiate/{companyId}")
    public ResponseEntity<ApiResponse<KybResponse>> initiateKyb(
            @PathVariable Long companyId) {
        KybResponse response = kybService.initiateKyb(companyId);
        return ResponseEntity.ok(ApiResponse.success("KYB initiated successfully", response));
    }

    @PostMapping("/submit/{companyId}")
    public ResponseEntity<ApiResponse<KybResponse>> submitKyb(
            @PathVariable Long companyId,
            @RequestBody KybSubmissionRequest request) {
        KybResponse response = kybService.submitKyb(companyId, request);
        return ResponseEntity.ok(ApiResponse.success("KYB submitted successfully", response));
    }

    @GetMapping("/status/{companyId}")
    public ResponseEntity<ApiResponse<KybResponse>> getKybStatus(
            @PathVariable Long companyId) {
        KybResponse response = kybService.getKybStatus(companyId);
        return ResponseEntity.ok(ApiResponse.success("KYB status retrieved", response));
    }

    @GetMapping("/permissions/{companyId}")
    public ResponseEntity<ApiResponse<KybStatusResponse>> getKybPermissions(
            @PathVariable Long companyId) {
        KybStatusResponse response = kybService.getKybPermissions(companyId);
        return ResponseEntity.ok(ApiResponse.success("KYB permissions retrieved", response));
    }

    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<KybResponse>>> getPendingReviews(Pageable pageable) {
        Page<KybResponse> response = kybService.getPendingReviews(pageable);
        return ResponseEntity.ok(ApiResponse.success("Pending KYB reviews retrieved", response));
    }

    @GetMapping("/admin/high-risk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KybResponse>>> getHighRiskVerifications() {
        List<KybResponse> response = kybService.getHighRiskVerifications();
        return ResponseEntity.ok(ApiResponse.success("High-risk verifications retrieved", response));
    }

    @PostMapping("/admin/{kybId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KybResponse>> reviewKyb(
            @PathVariable Long kybId,
            @AuthenticationPrincipal User admin,
            @RequestBody KybReviewRequest request) {
        KybResponse response = kybService.reviewKyb(kybId, admin.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("KYB reviewed successfully", response));
    }
}
