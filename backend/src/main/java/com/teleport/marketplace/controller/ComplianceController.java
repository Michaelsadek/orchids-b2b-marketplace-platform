package com.teleport.marketplace.controller;

import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.service.ComplianceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ComplianceService complianceService;

    @PatchMapping("/companies/{companyId}/sanctions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateSanctionsStatus(
            @PathVariable Long companyId,
            @RequestBody Map<String, String> request,
            @CurrentUser User admin) {

        String statusStr = request.get("status");
        String reason = request.get("reason");

        Company.SanctionsStatus status = Company.SanctionsStatus.valueOf(statusStr);
        complianceService.updateSanctionsStatus(companyId, status, reason, admin);

        return ResponseEntity.ok().body(Map.of("message", "Sanctions status updated successfully"));
    }
}
