package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.ApiResponse;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.entity.VerificationDocument;
import com.tradehub.marketplace.service.DocumentUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentUploadService documentService;

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canUploadToEntity(authentication, #entityType, #entityId)")
    public ResponseEntity<ApiResponse<VerificationDocument>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") VerificationDocument.DocumentType documentType,
            @RequestParam("entityType") VerificationDocument.EntityType entityType,
            @RequestParam("entityId") Long entityId,
            @AuthenticationPrincipal User user) throws IOException {

        VerificationDocument document = documentService.uploadDocument(
                file, documentType, entityType, entityId, user);
        return ResponseEntity.ok(ApiResponse.success("Document uploaded successfully", document));
    }

    @GetMapping("/{entityType}/{entityId}")
    @PreAuthorize("hasRole('ADMIN') or (authentication.principal.id == #entityId and #entityType.name() == 'USER')")
    public ResponseEntity<ApiResponse<List<VerificationDocument>>> getDocuments(
            @PathVariable VerificationDocument.EntityType entityType,
            @PathVariable Long entityId) {
        List<VerificationDocument> documents = documentService.getDocuments(entityType, entityId);
        return ResponseEntity.ok(ApiResponse.success("Documents retrieved", documents));
    }

    @GetMapping("/{entityType}/{entityId}/pending")
    @PreAuthorize("hasRole('ADMIN') or (authentication.principal.id == #entityId and #entityType.name() == 'USER')")
    public ResponseEntity<ApiResponse<List<VerificationDocument>>> getPendingDocuments(
            @PathVariable VerificationDocument.EntityType entityType,
            @PathVariable Long entityId) {
        List<VerificationDocument> documents = documentService.getPendingDocuments(entityType, entityId);
        return ResponseEntity.ok(ApiResponse.success("Pending documents retrieved", documents));
    }

    @PostMapping("/admin/{documentId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VerificationDocument>> reviewDocument(
            @PathVariable Long documentId,
            @RequestParam("status") VerificationDocument.DocumentStatus status,
            @RequestParam(value = "rejectionReason", required = false) String rejectionReason,
            @AuthenticationPrincipal User reviewer) {

        VerificationDocument document = documentService.reviewDocument(
                documentId, reviewer, status, rejectionReason);
        return ResponseEntity.ok(ApiResponse.success("Document reviewed successfully", document));
    }
}
