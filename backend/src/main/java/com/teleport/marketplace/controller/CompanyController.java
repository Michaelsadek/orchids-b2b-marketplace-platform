package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.dto.CompanyDTO;
import com.teleport.marketplace.dto.PageResponse;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
@Tag(name = "Companies", description = "Company management APIs")
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    @Operation(summary = "Get all companies with pagination")
    public ResponseEntity<ApiResponse<PageResponse<CompanyDTO>>> getAllCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.success(companyService.getAllCompanies(page, size, sortBy, sortDir)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get company by ID")
    public ResponseEntity<ApiResponse<CompanyDTO>> getCompanyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(companyService.getCompanyById(id)));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get companies by business type")
    public ResponseEntity<ApiResponse<PageResponse<CompanyDTO>>> getCompaniesByType(
            @PathVariable Company.BusinessType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(companyService.getCompaniesByType(type, page, size)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search companies")
    public ResponseEntity<ApiResponse<PageResponse<CompanyDTO>>> searchCompanies(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Company.BusinessType type,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) Boolean verified,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity
                .ok(ApiResponse.success(companyService.searchCompanies(query, type, country, verified, page, size)));
    }

    @GetMapping("/verified")
    @Operation(summary = "Get verified companies")
    public ResponseEntity<ApiResponse<List<CompanyDTO>>> getVerifiedCompanies() {
        return ResponseEntity.ok(ApiResponse.success(companyService.getVerifiedCompanies()));
    }

    @PostMapping
    @Operation(summary = "Create a new company")
    public ResponseEntity<ApiResponse<CompanyDTO>> createCompany(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CompanyDTO.CreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Company created successfully",
                companyService.createCompany(user.getId(), request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canUpdateCompany(authentication, #id)")
    @Operation(summary = "Update company")
    public ResponseEntity<ApiResponse<CompanyDTO>> updateCompany(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CompanyDTO.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Company updated successfully",
                companyService.updateCompany(id, user.getId(), request)));
    }

    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Verify company (Admin only)")
    public ResponseEntity<ApiResponse<CompanyDTO>> verifyCompany(
            @PathVariable Long id,
            @RequestParam Company.VerificationStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Company verification updated",
                companyService.verifyCompany(id, status)));
    }
}
