package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.service.TradeDocumentGenerationService;
import com.teleport.marketplace.service.TradeDocumentGenerationService.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Trade Document Controller
 * 
 * Auto-generates trade documents for orders.
 * Implements International Trade Centre standards.
 * 
 * Monetization:
 * - Draft documents: Free
 * - Final documents: Pro tier or pay-per-document
 */
@RestController
@RequestMapping("/api/orders/{orderId}/trade-documents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Trade Documents", description = "Auto-generated trade document endpoints")
public class TradeDocumentController {

    private final TradeDocumentGenerationService documentService;

    // ============================================================
    // PROFORMA INVOICE
    // ============================================================

    @GetMapping("/proforma-invoice")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Generate Proforma Invoice")
    public ResponseEntity<ApiResponse<ProformaInvoiceData>> generateProformaInvoice(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {

        ProformaInvoiceData invoice = documentService.generateProformaInvoice(orderId, user);
        return ResponseEntity.ok(ApiResponse.success(invoice));
    }

    // ============================================================
    // COMMERCIAL INVOICE
    // ============================================================

    @GetMapping("/commercial-invoice")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Generate Commercial Invoice")
    public ResponseEntity<ApiResponse<CommercialInvoiceData>> generateCommercialInvoice(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {

        CommercialInvoiceData invoice = documentService.generateCommercialInvoice(orderId, user);
        return ResponseEntity.ok(ApiResponse.success(invoice));
    }

    // ============================================================
    // PACKING LIST
    // ============================================================

    @GetMapping("/packing-list")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Generate Packing List")
    public ResponseEntity<ApiResponse<PackingListData>> generatePackingList(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {

        PackingListData packingList = documentService.generatePackingList(orderId, user);
        return ResponseEntity.ok(ApiResponse.success(packingList));
    }

    // ============================================================
    // CERTIFICATE OF ORIGIN
    // ============================================================

    @GetMapping("/certificate-of-origin")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Generate Certificate of Origin Draft")
    public ResponseEntity<ApiResponse<CertificateOfOriginData>> generateCertificateOfOrigin(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {

        CertificateOfOriginData coo = documentService.generateCertificateOfOriginDraft(orderId, user);
        return ResponseEntity.ok(ApiResponse.success(coo));
    }

    // ============================================================
    // DOCUMENT BUNDLE
    // ============================================================

    @GetMapping("/all")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessOrder(authentication, #orderId)")
    @Operation(summary = "Generate all trade documents bundle")
    public ResponseEntity<ApiResponse<DocumentBundle>> generateAllDocuments(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {

        ProformaInvoiceData proforma = documentService.generateProformaInvoice(orderId, user);
        PackingListData packingList = documentService.generatePackingList(orderId, user);
        CertificateOfOriginData coo = documentService.generateCertificateOfOriginDraft(orderId, user);

        // Commercial invoice requires order to be paid
        CommercialInvoiceData commercial = null;
        try {
            commercial = documentService.generateCommercialInvoice(orderId, user);
        } catch (IllegalStateException e) {
            // Order not yet paid, skip commercial invoice
            log.debug("Skipping commercial invoice generation: {}", e.getMessage());
        }

        return ResponseEntity.ok(ApiResponse.success(new DocumentBundle(
                proforma,
                commercial,
                packingList,
                coo)));
    }

    // ============================================================
    // RESPONSE DTOs
    // ============================================================

    public record DocumentBundle(
            ProformaInvoiceData proformaInvoice,
            CommercialInvoiceData commercialInvoice,
            PackingListData packingList,
            CertificateOfOriginData certificateOfOrigin) {
    }
}
