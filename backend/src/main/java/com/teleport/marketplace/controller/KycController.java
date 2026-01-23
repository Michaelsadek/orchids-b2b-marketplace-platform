package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.dto.KycDTO.*;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.service.KycVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
public class KycController {

    private final KycVerificationService kycService;

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<KycResponse>> initiateKyc(
            @AuthenticationPrincipal User user) {
        KycResponse response = kycService.initiateKyc(user.getId());
        return ResponseEntity.ok(ApiResponse.success("KYC initiated successfully", response));
    }

    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<KycResponse>> submitKyc(
            @AuthenticationPrincipal User user,
            @RequestBody KycSubmissionRequest request) {
        KycResponse response = kycService.submitKyc(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("KYC submitted successfully", response));
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<KycResponse>> getKycStatus(
            @AuthenticationPrincipal User user) {
        KycResponse response = kycService.getKycStatus(user.getId());
        return ResponseEntity.ok(ApiResponse.success("KYC status retrieved", response));
    }

    @GetMapping("/permissions")
    public ResponseEntity<ApiResponse<KycStatusResponse>> getKycPermissions(
            @AuthenticationPrincipal User user) {
        KycStatusResponse response = kycService.getKycPermissions(user.getId());
        return ResponseEntity.ok(ApiResponse.success("KYC permissions retrieved", response));
    }

    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<KycResponse>>> getPendingReviews(Pageable pageable) {
        Page<KycResponse> response = kycService.getPendingReviews(pageable);
        return ResponseEntity.ok(ApiResponse.success("Pending KYC reviews retrieved", response));
    }

    @GetMapping("/admin/high-risk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KycResponse>>> getHighRiskVerifications() {
        List<KycResponse> response = kycService.getHighRiskVerifications();
        return ResponseEntity.ok(ApiResponse.success("High-risk verifications retrieved", response));
    }

    @PostMapping("/admin/{kycId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KycResponse>> reviewKyc(
            @PathVariable Long kycId,
            @AuthenticationPrincipal User admin,
            @RequestBody KycReviewRequest request) {
        KycResponse response = kycService.reviewKyc(kycId, admin.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("KYC reviewed successfully", response));
    }
}
