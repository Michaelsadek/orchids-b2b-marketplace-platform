package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.dto.PageResponse;
import com.teleport.marketplace.dto.RFQDTO;
import com.teleport.marketplace.entity.AuditLog;
import com.teleport.marketplace.entity.RFQ;
import com.teleport.marketplace.entity.RFQBid;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.service.AuditLogService;
import com.teleport.marketplace.service.RFQService;
import com.teleport.marketplace.security.RateLimit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SECURITY HARDENED RFQ Controller
 * - All endpoints require authentication
 * - Role-based access control via @PreAuthorize
 * - Ownership validation in service layer
 * - Input validation and pagination limits
 * - Audit logging for all sensitive operations
 */
@RestController
@RequestMapping("/api/rfq")
@RequiredArgsConstructor
@Validated
@Tag(name = "RFQ", description = "Request for Quotation management APIs")
public class RFQController {

    private final RFQService rfqService;
    private final AuditLogService auditLogService;

    // Maximum pagination size to prevent DoS
    private static final int MAX_PAGE_SIZE = 100;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all RFQs with pagination")
    public ResponseEntity<ApiResponse<PageResponse<RFQDTO.RFQResponse>>> getAllRFQs(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") @Pattern(regexp = "^(createdAt|closingDate|title)$") String sortBy,
            @RequestParam(defaultValue = "desc") @Pattern(regexp = "^(asc|desc)$") String sortDir) {

        // Enforce maximum page size
        size = Math.min(size, MAX_PAGE_SIZE);
        return ResponseEntity.ok(ApiResponse.success(rfqService.getAllRFQs(page, size, sortBy, sortDir)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessRFQ(authentication, #id)")
    @Operation(summary = "Get RFQ by ID")
    public ResponseEntity<ApiResponse<RFQDTO.RFQResponse>> getRFQById(
            @PathVariable @Min(1) Long id,
            @AuthenticationPrincipal User user) {

        // Evaluator validates access rights
        return ResponseEntity.ok(ApiResponse.success(rfqService.getRFQById(id, user)));
    }

    @GetMapping("/open")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get open RFQs available for bidding")
    public ResponseEntity<ApiResponse<PageResponse<RFQDTO.RFQResponse>>> getOpenRFQs(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size) {

        size = Math.min(size, MAX_PAGE_SIZE);
        return ResponseEntity.ok(ApiResponse.success(rfqService.getOpenRFQs(page, size)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('IMPORTER', 'ADMIN')")
    @Operation(summary = "Get current user's RFQs")
    public ResponseEntity<ApiResponse<PageResponse<RFQDTO.RFQResponse>>> getMyRFQs(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size) {

        size = Math.min(size, MAX_PAGE_SIZE);
        return ResponseEntity.ok(ApiResponse.success(rfqService.getRFQsByImporter(user.getId(), page, size)));
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search RFQs")
    public ResponseEntity<ApiResponse<PageResponse<RFQDTO.RFQResponse>>> searchRFQs(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) RFQ.RfqStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String destination,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size) {

        // Sanitize and limit query length
        if (query != null && query.length() > 200) {
            query = query.substring(0, 200);
        }

        size = Math.min(size, MAX_PAGE_SIZE);
        return ResponseEntity
                .ok(ApiResponse.success(rfqService.searchRFQs(query, status, category, destination, page, size)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('IMPORTER', 'ADMIN')")
    @RateLimit(limit = 5, windowSeconds = 3600) // Limit to 5 RFQ creations per hour
    @Operation(summary = "Create a new RFQ")
    public ResponseEntity<ApiResponse<RFQDTO.RFQResponse>> createRFQ(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody RFQDTO.CreateRequest request) {

        RFQDTO.RFQResponse result = rfqService.createRFQ(user.getId(), request);

        // Audit log
        auditLogService.logAuditEvent(
                AuditLog.AuditAction.RFQ_CREATED,
                "RFQ",
                result.getId(),
                "RFQ created: " + result.getTitle(),
                true);

        return ResponseEntity.ok(ApiResponse.success("RFQ created successfully", result));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('IMPORTER', 'ADMIN') && @resourceAccessEvaluator.canAccessRFQ(authentication, #id)")
    @Operation(summary = "Update RFQ")
    public ResponseEntity<ApiResponse<RFQDTO.RFQResponse>> updateRFQ(
            @PathVariable @Min(1) Long id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody RFQDTO.UpdateRequest request) {

        // Evaluator validates ownership
        RFQDTO.RFQResponse result = rfqService.updateRFQ(id, user, request);

        auditLogService.logAuditEvent(
                AuditLog.AuditAction.RFQ_UPDATED,
                "RFQ",
                id,
                "RFQ updated",
                true);

        return ResponseEntity.ok(ApiResponse.success("RFQ updated successfully", result));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('IMPORTER', 'ADMIN') && @resourceAccessEvaluator.canAccessRFQ(authentication, #id)")
    @Operation(summary = "Update RFQ status")
    public ResponseEntity<ApiResponse<RFQDTO.RFQResponse>> updateRFQStatus(
            @PathVariable @Min(1) Long id,
            @AuthenticationPrincipal User user,
            @RequestParam RFQ.RfqStatus status) {

        RFQDTO.RFQResponse result = rfqService.updateRFQStatus(id, user, status);

        auditLogService.logAuditEvent(
                AuditLog.AuditAction.RFQ_UPDATED,
                "RFQ",
                id,
                "RFQ status updated to: " + status,
                true);

        return ResponseEntity.ok(ApiResponse.success("RFQ status updated", result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('IMPORTER', 'ADMIN') && @resourceAccessEvaluator.canAccessRFQ(authentication, #id)")
    @Operation(summary = "Delete RFQ (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deleteRFQ(
            @PathVariable @Min(1) Long id,
            @AuthenticationPrincipal User user) {

        rfqService.deleteRFQ(id, user);

        auditLogService.logAuditEvent(
                AuditLog.AuditAction.RFQ_CANCELLED,
                "RFQ",
                id,
                "RFQ deleted by user: " + user.getEmail(),
                true);

        return ResponseEntity.ok(ApiResponse.success("RFQ deleted successfully", null));
    }

    // ==================== BID ENDPOINTS ====================

    @GetMapping("/{rfqId}/bids")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessRFQ(authentication, #rfqId)")
    @Operation(summary = "Get bids for an RFQ")
    public ResponseEntity<ApiResponse<List<RFQDTO.BidDTO>>> getBidsByRFQ(
            @PathVariable @Min(1) Long rfqId,
            @AuthenticationPrincipal User user) {

        // Evaluator validates user can view bids (RFQ owner or Admin)
        return ResponseEntity.ok(ApiResponse.success(rfqService.getBidsByRFQ(rfqId, user)));
    }

    @GetMapping("/bids/my")
    @PreAuthorize("hasAnyRole('EXPORTER', 'ADMIN')")
    @Operation(summary = "Get current user's bids")
    public ResponseEntity<ApiResponse<List<RFQDTO.BidDTO>>> getMyBids(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(ApiResponse.success(rfqService.getBidsByExporter(user.getId())));
    }

    @PostMapping("/{rfqId}/bids")
    @PreAuthorize("hasAnyRole('EXPORTER', 'ADMIN')")
    @RateLimit(limit = 10, windowSeconds = 60)
    @Operation(summary = "Submit a bid for an RFQ")
    public ResponseEntity<ApiResponse<RFQDTO.BidDTO>> createBid(
            @PathVariable @Min(1) Long rfqId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody RFQDTO.CreateBidRequest request) {

        RFQDTO.BidDTO result = rfqService.createBid(rfqId, user, request);

        auditLogService.logAuditEvent(
                AuditLog.AuditAction.BID_SUBMITTED,
                "RFQBid",
                result.getId(),
                "Bid submitted for RFQ: " + rfqId,
                true);

        return ResponseEntity.ok(ApiResponse.success("Bid submitted successfully", result));
    }

    @PatchMapping("/bids/{bidId}/status")
    @PreAuthorize("hasAnyRole('IMPORTER', 'ADMIN') && @resourceAccessEvaluator.canAccessBid(authentication, #bidId)")
    @Operation(summary = "Update bid status (accept/reject)")
    public ResponseEntity<ApiResponse<RFQDTO.BidDTO>> updateBidStatus(
            @PathVariable @Min(1) Long bidId,
            @AuthenticationPrincipal User user,
            @RequestParam RFQBid.BidStatus status) {

        RFQDTO.BidDTO result = rfqService.updateBidStatus(bidId, user, status);

        AuditLog.AuditAction action = status == RFQBid.BidStatus.ACCEPTED ? AuditLog.AuditAction.BID_ACCEPTED
                : AuditLog.AuditAction.BID_REJECTED;

        auditLogService.logAuditEvent(
                action,
                "RFQBid",
                bidId,
                "Bid status updated to: " + status,
                true);

        return ResponseEntity.ok(ApiResponse.success("Bid status updated", result));
    }
}
