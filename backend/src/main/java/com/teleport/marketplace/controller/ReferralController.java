package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.ReferralService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/referrals")
@RequiredArgsConstructor
public class ReferralController {

    private final ReferralService referralService;
    private final CompanyRepository companyRepository;

    @GetMapping("/code")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<String>> getMyReferralCode(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        Company company = companyRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        String code = referralService.generateReferralCode(company);
        return ResponseEntity.ok(ApiResponse.success("Referral code generated", code));
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<Void>> applyReferralCode(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam String code) {

        Company company = companyRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        referralService.processReferral(code, company);
        return ResponseEntity.ok(ApiResponse.success("Referral code applied", null));
    }
}
