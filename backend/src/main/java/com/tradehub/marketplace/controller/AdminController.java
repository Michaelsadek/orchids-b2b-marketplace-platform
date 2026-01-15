package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.entity.Company;
import com.tradehub.marketplace.entity.FraudFlag;
import com.tradehub.marketplace.entity.IndividualProfile;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.repository.CompanyRepository;
import com.tradehub.marketplace.repository.IndividualProfileRepository;
import com.tradehub.marketplace.repository.UserRepository;
import com.tradehub.marketplace.security.FraudDetectionService;
import com.tradehub.marketplace.security.UserDetailsImpl;
import com.tradehub.marketplace.service.KybVerificationService;
import com.tradehub.marketplace.service.KycVerificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Administrative APIs for KYC/KYB and platform management")
@SuppressWarnings("null")
public class AdminController {

    private final KycVerificationService kycService;
    private final KybVerificationService kybService;
    private final FraudDetectionService fraudService;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final IndividualProfileRepository individualRepository;

    public AdminController(KycVerificationService kycService,
            KybVerificationService kybService,
            FraudDetectionService fraudService,
            UserRepository userRepository,
            CompanyRepository companyRepository,
            IndividualProfileRepository individualRepository) {
        this.kycService = kycService;
        this.kybService = kybService;
        this.fraudService = fraudService;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.individualRepository = individualRepository;
    }

    @GetMapping("/kyc/pending")
    public List<IndividualProfile> getPendingKyc() {
        return individualRepository.findAll().stream()
                .filter(p -> p.getKycStatus() == IndividualProfile.KycStatus.PENDING)
                .toList();
    }

    @PostMapping("/kyc/{id}/review")
    public ResponseEntity<?> reviewKyc(@AuthenticationPrincipal UserDetailsImpl admin, @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        if (admin == null || admin.getId() == null)
            throw new IllegalArgumentException("Admin ID is required");
        User adminUser = userRepository.findById(admin.getId()).orElseThrow();
        kycService.reviewKyc(id, (Boolean) request.get("approved"), (String) request.get("notes"), adminUser);
        return ResponseEntity.ok("KYC reviewed");
    }

    @GetMapping("/kyb/pending")
    public List<Company> getPendingKyb() {
        return companyRepository.findAll().stream()
                .filter(c -> c.getKybStatus() == Company.KybStatus.PENDING)
                .toList();
    }

    @PostMapping("/kyb/{id}/review")
    public ResponseEntity<?> reviewKyb(@AuthenticationPrincipal UserDetailsImpl admin, @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        if (admin == null || admin.getId() == null)
            throw new IllegalArgumentException("Admin ID is required");
        User adminUser = userRepository.findById(admin.getId()).orElseThrow();
        kybService.reviewKyb(id, (Boolean) request.get("approved"), (String) request.get("notes"), adminUser);
        return ResponseEntity.ok("KYB reviewed");
    }

    @PostMapping("/users/{id}/flag")
    public ResponseEntity<?> flagUser(@PathVariable Long id, @RequestBody Map<String, String> request) {
        User user = userRepository.findById(id).orElseThrow();
        fraudService.flagUser(user, FraudFlag.Severity.valueOf(request.get("severity")),
                request.get("reason"), request.get("description"));
        return ResponseEntity.ok("User flagged");
    }
}
