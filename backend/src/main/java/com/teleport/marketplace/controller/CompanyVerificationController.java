package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.CompanyDocument.DocumentType;
import com.teleport.marketplace.service.CompanyVerificationService;
import com.teleport.marketplace.service.CompanyVerificationService.VerificationSummary;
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

import java.util.List;

/**
 * Company Verification Controller
 * 
 * Handles company legal document verification workflow.
 * Implements FATF Recommendation 10 (Customer Due Diligence).
 */
@RestController
@RequestMapping("/api/companies/{companyId}/verification")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Company Verification", description = "Company legal document verification endpoints")
public class CompanyVerificationController {

    private final CompanyVerificationService verificationService;

    // ============================================================
    // DOCUMENT MANAGEMENT
    // ============================================================

    @PostMapping("/documents")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canManageCompany(authentication, #companyId)")
    @Operation(summary = "Upload a company legal document")
    public ResponseEntity<ApiResponse<CompanyDocument>> uploadDocument(
            @PathVariable Long companyId,
            @Valid @RequestBody DocumentUploadRequest request,
            @AuthenticationPrincipal User user) {

        Company company = getCompanyById(companyId);

        CompanyDocument document = verificationService.uploadDocument(
                company,
                request.documentType(),
                request.fileId(),
                request.filename(),
                request.fileHash(),
                user);

        return ResponseEntity.ok(ApiResponse.success(document));
    }

    @GetMapping("/documents")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canManageCompany(authentication, #companyId)")
    @Operation(summary = "Get all company documents")
    public ResponseEntity<ApiResponse<List<CompanyDocument>>> getDocuments(
            @PathVariable Long companyId) {

        // Would query documents from repository
        return ResponseEntity.ok(ApiResponse.success(List.of()));
    }

    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canManageCompany(authentication, #companyId)")
    @Operation(summary = "Get verification summary for company")
    public ResponseEntity<ApiResponse<VerificationSummary>> getVerificationSummary(
            @PathVariable Long companyId) {

        Company company = getCompanyById(companyId);
        VerificationSummary summary = verificationService.getVerificationSummary(company);

        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/missing-documents")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canManageCompany(authentication, #companyId)")
    @Operation(summary = "Get list of missing mandatory documents")
    public ResponseEntity<ApiResponse<List<DocumentType>>> getMissingDocuments(
            @PathVariable Long companyId) {

        Company company = getCompanyById(companyId);
        List<DocumentType> missing = verificationService.getMissingMandatoryDocuments(company);

        return ResponseEntity.ok(ApiResponse.success(missing));
    }

    // ============================================================
    // ADMIN VERIFICATION (Admin only)
    // ============================================================

    @PostMapping("/documents/{documentId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Verify a company document")
    public ResponseEntity<ApiResponse<CompanyDocument>> verifyDocument(
            @PathVariable Long companyId,
            @PathVariable Long documentId,
            @AuthenticationPrincipal User admin) {

        CompanyDocument document = verificationService.verifyDocument(documentId, admin);
        return ResponseEntity.ok(ApiResponse.success(document));
    }

    @PostMapping("/documents/{documentId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Reject a company document")
    public ResponseEntity<ApiResponse<CompanyDocument>> rejectDocument(
            @PathVariable Long companyId,
            @PathVariable Long documentId,
            @Valid @RequestBody DocumentRejectionRequest request,
            @AuthenticationPrincipal User admin) {

        CompanyDocument document = verificationService.rejectDocument(documentId, admin, request.reason());
        return ResponseEntity.ok(ApiResponse.success(document));
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private Company getCompanyById(Long companyId) {
        // Would use CompanyRepository
        throw new UnsupportedOperationException("Company lookup not implemented");
    }

    // ============================================================
    // REQUEST DTOs
    // ============================================================

    public record DocumentUploadRequest(
            @NotNull DocumentType documentType,
            @NotNull Long fileId,
            @NotNull String filename,
            @NotNull String fileHash) {
    }

    public record DocumentRejectionRequest(
            @NotNull String reason) {
    }
}
