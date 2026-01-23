package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.OrderDocument.DocumentType;
import com.teleport.marketplace.service.OrderDocumentService;
import com.teleport.marketplace.service.OrderDocumentService.DocumentChecklist;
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
 * Order Document Controller
 * 
 * Manages per-order document collection workflow.
 * Implements WTO Trade Facilitation Agreement requirements.
 */
@RestController
@RequestMapping("/api/orders/{orderId}/documents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order Documents", description = "Per-order document management endpoints")
public class OrderDocumentController {

    private final OrderDocumentService documentService;

    // ============================================================
    // DOCUMENT CHECKLIST
    // ============================================================

    @GetMapping("/checklist")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Get document checklist for an order")
    public ResponseEntity<ApiResponse<DocumentChecklist>> getDocumentChecklist(
            @PathVariable Long orderId) {

        DocumentChecklist checklist = documentService.getDocumentChecklist(orderId);
        return ResponseEntity.ok(ApiResponse.success(checklist));
    }

    @GetMapping("/can-proceed")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Check if order can proceed to shipment")
    public ResponseEntity<ApiResponse<CanProceedResponse>> canProceedToShipment(
            @PathVariable Long orderId) {

        boolean canProceed = documentService.canProceedToShipment(orderId);
        DocumentChecklist checklist = documentService.getDocumentChecklist(orderId);

        return ResponseEntity.ok(ApiResponse.success(new CanProceedResponse(
                canProceed,
                checklist.isComplete(),
                checklist.getMissingDocumentTypes())));
    }

    // ============================================================
    // DOCUMENT UPLOAD
    // ============================================================

    @PostMapping
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Upload a document for an order")
    public ResponseEntity<ApiResponse<OrderDocument>> uploadDocument(
            @PathVariable Long orderId,
            @Valid @RequestBody DocumentUploadRequest request,
            @AuthenticationPrincipal User user) {

        OrderDocument document = documentService.uploadDocument(
                orderId,
                request.documentType(),
                request.fileId(),
                request.filename(),
                request.fileHash(),
                user);

        return ResponseEntity.ok(ApiResponse.success(document));
    }

    @PostMapping("/reuse")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Reuse a previously verified document")
    public ResponseEntity<ApiResponse<OrderDocument>> reuseDocument(
            @PathVariable Long orderId,
            @Valid @RequestBody DocumentReuseRequest request,
            @AuthenticationPrincipal User user) {

        OrderDocument document = documentService.reuseDocument(
                orderId,
                request.documentType(),
                request.sourceDocumentId(),
                user);

        return ResponseEntity.ok(ApiResponse.success(document));
    }

    @GetMapping("/reusable")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get reusable documents for current user")
    public ResponseEntity<ApiResponse<List<OrderDocument>>> getReusableDocuments(
            @PathVariable Long orderId,
            @RequestParam DocumentType documentType,
            @AuthenticationPrincipal User user) {

        List<OrderDocument> documents = documentService.getReusableDocuments(user.getId(), documentType);
        return ResponseEntity.ok(ApiResponse.success(documents));
    }

    // ============================================================
    // DOCUMENT VERIFICATION (Admin only)
    // ============================================================

    @PostMapping("/{documentId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Verify an order document")
    public ResponseEntity<ApiResponse<OrderDocument>> verifyDocument(
            @PathVariable Long orderId,
            @PathVariable Long documentId,
            @AuthenticationPrincipal User admin) {

        OrderDocument document = documentService.verifyDocument(documentId, admin);
        return ResponseEntity.ok(ApiResponse.success(document));
    }

    @PostMapping("/{documentId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Reject an order document")
    public ResponseEntity<ApiResponse<OrderDocument>> rejectDocument(
            @PathVariable Long orderId,
            @PathVariable Long documentId,
            @Valid @RequestBody DocumentRejectionRequest request,
            @AuthenticationPrincipal User admin) {

        OrderDocument document = documentService.rejectDocument(documentId, admin, request.reason());
        return ResponseEntity.ok(ApiResponse.success(document));
    }

    // ============================================================
    // REQUEST/RESPONSE DTOs
    // ============================================================

    public record DocumentUploadRequest(
            @NotNull DocumentType documentType,
            @NotNull Long fileId,
            @NotNull String filename,
            @NotNull String fileHash) {
    }

    public record DocumentReuseRequest(
            @NotNull DocumentType documentType,
            @NotNull Long sourceDocumentId) {
    }

    public record DocumentRejectionRequest(
            @NotNull String reason) {
    }

    public record CanProceedResponse(
            boolean canProceed,
            boolean documentsComplete,
            List<DocumentType> missingDocuments) {
    }
}
