package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.CompanyDocument.DocumentStatus;
import com.teleport.marketplace.entity.Order.OrderStatus;
import com.teleport.marketplace.repository.*;
import com.teleport.marketplace.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Enterprise Admin Controller
 * 
 * Comprehensive admin API for managing enterprise features:
 * - Company verification
 * - Order documents
 * - Escrow management
 * - Disputes
 * - Trust scores
 * - Users
 * 
 * Requires ADMIN role for all endpoints.
 */
@RestController
@RequestMapping("/api/admin/enterprise")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Enterprise Admin", description = "Enterprise feature management endpoints")
public class EnterpriseAdminController {

        private final CompanyRepository companyRepository;
        private final CompanyDocumentRepository companyDocumentRepository;
        private final OrderRepository orderRepository;
        private final OrderDocumentRepository orderDocumentRepository;
        private final ShipmentMilestoneRepository milestoneRepository;
        private final DisputeRepository disputeRepository;
        private final UserRepository userRepository;
        private final AuditLogRepository auditLogRepository;
        private final DualControlApprovalRepository dualControlRepository;

        private final CompanyVerificationService verificationService;
        private final OrderDocumentService orderDocumentService;
        private final ShipmentMilestoneService milestoneService;
        private final TrustScoreService trustScoreService;
        private final AuditLogService auditLogService;

        // ============================================================
        // DASHBOARD OVERVIEW
        // ============================================================

        @GetMapping("/overview")
        @Operation(summary = "Get enterprise dashboard overview statistics")
        public ResponseEntity<ApiResponse<EnterpriseOverview>> getEnterpriseOverview() {
                long totalCompanies = companyRepository.count();
                long verifiedCompanies = companyRepository.countByLegalVerificationStatus(
                                Company.LegalVerificationStatus.VERIFIED);
                long pendingCompanies = companyRepository.countByLegalVerificationStatus(
                                Company.LegalVerificationStatus.PENDING);
                long pendingCompanyDocs = companyDocumentRepository.countByStatus(DocumentStatus.PENDING);
                long pendingOrderDocs = orderDocumentRepository.countByStatus(
                                OrderDocument.DocumentStatus.UPLOADED);
                long totalOrders = orderRepository.count();
                long openDisputes = disputeRepository.countByStatus(Dispute.DisputeStatus.OPEN);
                long pendingDualControl = dualControlRepository.countByStatus(
                                DualControlApproval.ApprovalStatus.PENDING_SECOND);
                long totalUsers = userRepository.count();

                EnterpriseOverview overview = new EnterpriseOverview(
                                totalCompanies,
                                verifiedCompanies,
                                pendingCompanies,
                                pendingCompanyDocs,
                                pendingOrderDocs,
                                totalOrders,
                                openDisputes,
                                pendingDualControl,
                                totalUsers,
                                LocalDateTime.now());

                return ResponseEntity.ok(ApiResponse.success(overview));
        }

        @GetMapping("/activity")
        @Operation(summary = "Get recent platform activity")
        public ResponseEntity<ApiResponse<List<ActivityItem>>> getRecentActivity(
                        @RequestParam(defaultValue = "20") int limit) {

                Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "timestamp"));
                List<AuditLog> logs = auditLogRepository.findAll(pageable).getContent();

                List<ActivityItem> activities = logs.stream()
                                .map(log -> new ActivityItem(
                                                log.getId(),
                                                log.getActionType(),
                                                log.getEntityType(),
                                                log.getEntityId(),
                                                log.getDescription(),
                                                log.getUser() != null ? log.getUser().getName() : "System",
                                                log.getTimestamp()))
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(activities));
        }

        // ============================================================
        // COMPANY VERIFICATION QUEUE
        // ============================================================

        @GetMapping("/verification/queue")
        @Operation(summary = "Get pending company document verifications")
        public ResponseEntity<ApiResponse<List<PendingVerification>>> getVerificationQueue() {
                List<CompanyDocument> pendingDocs = companyDocumentRepository.findPendingDocumentsForReview();

                List<PendingVerification> verifications = pendingDocs.stream()
                                .map(doc -> new PendingVerification(
                                                doc.getId(),
                                                doc.getCompany().getId(),
                                                doc.getCompany().getCompanyName(),
                                                doc.getDocumentType().name(),
                                                doc.getDocumentType().getDisplayName(),
                                                doc.getOriginalFilename(),
                                                doc.getStatus().name(),
                                                doc.getCreatedAt()))
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(verifications));
        }

        @GetMapping("/verification/companies")
        @Operation(summary = "Get companies with verification status")
        public ResponseEntity<ApiResponse<List<CompanyVerificationItem>>> getCompanyVerifications(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size) {

                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
                List<Company> companies = companyRepository.findAll(pageable).getContent();

                List<CompanyVerificationItem> items = companies.stream()
                                .map(c -> {
                                        CompanyVerificationService.VerificationSummary summary = verificationService
                                                        .getVerificationSummary(c);
                                        return new CompanyVerificationItem(
                                                        c.getId(),
                                                        c.getCompanyName(),
                                                        c.getCountry(),
                                                        c.getTradeType() != null ? c.getTradeType().name()
                                                                        : "IMPORT_EXPORT",
                                                        c.getLegalVerificationStatus() != null
                                                                        ? c.getLegalVerificationStatus().name()
                                                                        : "UNVERIFIED",
                                                        c.getTrustScore() != null ? c.getTrustScore() : 0,
                                                        summary.verified(),
                                                        summary.totalRequired(),
                                                        c.getCreatedAt());
                                })
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(items));
        }

        @PostMapping("/verification/documents/{documentId}/verify")
        @Operation(summary = "Verify a company document")
        public ResponseEntity<ApiResponse<CompanyDocument>> verifyDocument(
                        @PathVariable Long documentId,
                        @AuthenticationPrincipal User admin) {

                CompanyDocument doc = verificationService.verifyDocument(documentId, admin);
                return ResponseEntity.ok(ApiResponse.success(doc));
        }

        @PostMapping("/verification/documents/{documentId}/reject")
        @Operation(summary = "Reject a company document")
        public ResponseEntity<ApiResponse<CompanyDocument>> rejectDocument(
                        @PathVariable Long documentId,
                        @Valid @RequestBody RejectionRequest request,
                        @AuthenticationPrincipal User admin) {

                CompanyDocument doc = verificationService.rejectDocument(documentId, admin, request.reason());
                return ResponseEntity.ok(ApiResponse.success(doc));
        }

        // ============================================================
        // ORDER DOCUMENT MANAGEMENT
        // ============================================================

        @GetMapping("/orders/document-queue")
        @Operation(summary = "Get orders with pending document verification")
        public ResponseEntity<ApiResponse<List<OrderDocumentQueue>>> getOrderDocumentQueue() {
                List<Order> ordersWithPendingDocs = orderRepository.findByStatus(OrderStatus.DOCUMENTS_PENDING);

                List<OrderDocumentQueue> queue = ordersWithPendingDocs.stream()
                                .map(order -> {
                                        OrderDocumentService.DocumentChecklist checklist = orderDocumentService
                                                        .getDocumentChecklist(order.getId());
                                        return new OrderDocumentQueue(
                                                        order.getId(),
                                                        order.getOrderNumber(),
                                                        order.getBuyerCompany().getCompanyName(),
                                                        order.getSellerCompany().getCompanyName(),
                                                        checklist.completedCount(),
                                                        checklist.requiredDocuments().size(),
                                                        checklist.pendingCount(),
                                                        order.getCreatedAt());
                                })
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(queue));
        }

        @PostMapping("/orders/documents/{documentId}/verify")
        @Operation(summary = "Verify an order document")
        public ResponseEntity<ApiResponse<OrderDocument>> verifyOrderDocument(
                        @PathVariable Long documentId,
                        @AuthenticationPrincipal User admin) {

                OrderDocument doc = orderDocumentService.verifyDocument(documentId, admin);
                return ResponseEntity.ok(ApiResponse.success(doc));
        }

        @PostMapping("/orders/documents/{documentId}/reject")
        @Operation(summary = "Reject an order document")
        public ResponseEntity<ApiResponse<OrderDocument>> rejectOrderDocument(
                        @PathVariable Long documentId,
                        @Valid @RequestBody RejectionRequest request,
                        @AuthenticationPrincipal User admin) {

                OrderDocument doc = orderDocumentService.rejectDocument(documentId, admin, request.reason());
                return ResponseEntity.ok(ApiResponse.success(doc));
        }

        // ============================================================
        // ESCROW & DUAL CONTROL
        // ============================================================

        @GetMapping("/escrow/pending-approvals")
        @Operation(summary = "Get pending dual-control approvals")
        public ResponseEntity<ApiResponse<List<DualControlItem>>> getPendingApprovals() {
                List<DualControlApproval> pending = dualControlRepository.findPendingApprovals();

                List<DualControlItem> items = pending.stream()
                                .map(a -> new DualControlItem(
                                                a.getId(),
                                                a.getOperationType().name(),
                                                a.getOperationType().getDisplayName(),
                                                a.getReferenceType(),
                                                a.getReferenceId(),
                                                a.getFirstApprover().getName(),
                                                a.getFirstApprovedAt(),
                                                a.getFirstApprovalNotes(),
                                                a.getExpiresAt()))
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(items));
        }

        @PostMapping("/escrow/approvals/{approvalId}/approve")
        @Operation(summary = "Second-approve a dual control request")
        public ResponseEntity<ApiResponse<DualControlApproval>> approveRequest(
                        @PathVariable Long approvalId,
                        @Valid @RequestBody ApprovalRequest request,
                        @AuthenticationPrincipal User admin) {

                DualControlApproval approval = dualControlRepository.findById(approvalId)
                                .orElseThrow(() -> new IllegalArgumentException("Approval not found"));

                approval.secondApprove(admin, request.notes());
                dualControlRepository.save(approval);

                auditLogService.log(admin, "DUAL_CONTROL_APPROVED", "DualControlApproval",
                                approvalId, "Second approval granted", null, null);

                return ResponseEntity.ok(ApiResponse.success(approval));
        }

        @PostMapping("/escrow/approvals/{approvalId}/reject")
        @Operation(summary = "Reject a dual control request")
        public ResponseEntity<ApiResponse<DualControlApproval>> rejectRequest(
                        @PathVariable Long approvalId,
                        @Valid @RequestBody RejectionRequest request,
                        @AuthenticationPrincipal User admin) {

                DualControlApproval approval = dualControlRepository.findById(approvalId)
                                .orElseThrow(() -> new IllegalArgumentException("Approval not found"));

                approval.reject(admin, request.reason());
                dualControlRepository.save(approval);

                auditLogService.log(admin, "DUAL_CONTROL_REJECTED", "DualControlApproval",
                                approvalId, "Request rejected: " + request.reason(), null, null);

                return ResponseEntity.ok(ApiResponse.success(approval));
        }

        // ============================================================
        // DISPUTE MANAGEMENT
        // ============================================================

        @GetMapping("/disputes")
        @Operation(summary = "Get all disputes")
        public ResponseEntity<ApiResponse<List<DisputeItem>>> getDisputes(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(required = false) String status) {

                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

                Page<Dispute> disputes;
                if (status != null && !status.isEmpty()) {
                        Dispute.DisputeStatus filterStatus = Dispute.DisputeStatus.valueOf(status);
                        disputes = disputeRepository.findByStatus(filterStatus, pageable);
                } else {
                        disputes = disputeRepository.findAll(pageable);
                }

                List<DisputeItem> items = disputes.stream()
                                .map(d -> new DisputeItem(
                                                d.getId(),
                                                d.getTitle(),
                                                d.getRaisedBy() != null ? d.getRaisedBy().getName() : "Unknown",
                                                d.getAgainstCompany() != null ? d.getAgainstCompany().getCompanyName()
                                                                : "Unknown",
                                                d.getDisputeType() != null ? d.getDisputeType().name() : "OTHER",
                                                d.getStatus().name(),
                                                d.getCreatedAt(),
                                                d.getResolvedAt()))
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(items));
        }

        @PostMapping("/disputes/{disputeId}/resolve")
        @Operation(summary = "Resolve a dispute")
        public ResponseEntity<ApiResponse<Dispute>> resolveDispute(
                        @PathVariable Long disputeId,
                        @Valid @RequestBody DisputeResolutionRequest request,
                        @AuthenticationPrincipal User admin) {

                Dispute dispute = disputeRepository.findById(disputeId)
                                .orElseThrow(() -> new IllegalArgumentException("Dispute not found"));

                dispute.setResolution(Dispute.DisputeResolution.valueOf(request.resolution()));
                dispute.setResolutionNotes(request.notes());
                dispute.setResolvedBy(admin);
                dispute.setResolvedAt(LocalDateTime.now());
                dispute.setStatus(Dispute.DisputeStatus.RESOLVED);
                disputeRepository.save(dispute);

                auditLogService.log(admin, "DISPUTE_RESOLVED", "Dispute",
                                disputeId, "Dispute resolved: " + request.resolution(), null, null);

                return ResponseEntity.ok(ApiResponse.success(dispute));
        }

        // ============================================================
        // TRUST SCORE MANAGEMENT
        // ============================================================

        @PostMapping("/companies/{companyId}/trust-score/adjust")
        @Operation(summary = "Manually adjust company trust score")
        public ResponseEntity<ApiResponse<TrustScoreResult>> adjustTrustScore(
                        @PathVariable Long companyId,
                        @Valid @RequestBody TrustScoreAdjustment request,
                        @AuthenticationPrincipal User admin) {

                Company company = companyRepository.findById(companyId)
                                .orElseThrow(() -> new IllegalArgumentException("Company not found"));

                // Large adjustments require dual control
                if (Math.abs(request.adjustment()) > 10) {
                        DualControlApproval approval = DualControlApproval.initiate(
                                        DualControlApproval.OperationType.TRUST_SCORE_MANUAL_ADJUST,
                                        "Company",
                                        companyId,
                                        admin,
                                        String.format("Adjust trust score by %+d: %s", request.adjustment(),
                                                        request.reason()));
                        dualControlRepository.save(approval);

                        return ResponseEntity.ok(ApiResponse.success(new TrustScoreResult(
                                        false,
                                        "Large adjustment requires dual control. Approval ID: " + approval.getId(),
                                        company.getTrustScore(),
                                        company.getTrustScore())));
                }

                int oldScore = company.getTrustScore() != null ? company.getTrustScore() : 0;
                int newScore = Math.max(0, Math.min(100, oldScore + request.adjustment()));
                company.setTrustScore(newScore);
                companyRepository.save(company);

                auditLogService.log(admin, "TRUST_SCORE_ADJUSTED", "Company",
                                companyId, String.format("Trust score adjusted: %d -> %d (%s)",
                                                oldScore, newScore, request.reason()),
                                null, null);

                return ResponseEntity.ok(ApiResponse.success(new TrustScoreResult(
                                true,
                                "Trust score adjusted",
                                oldScore,
                                newScore)));
        }

        // ============================================================
        // USER MANAGEMENT
        // ============================================================

        @GetMapping("/users")
        @Operation(summary = "Get all users")
        public ResponseEntity<ApiResponse<List<UserItem>>> getUsers(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size) {

                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
                List<User> users = userRepository.findAll(pageable).getContent();

                List<UserItem> items = users.stream()
                                .map(u -> new UserItem(
                                                u.getId(),
                                                u.getName(),
                                                u.getEmail(),
                                                u.getRole().name(),
                                                u.getIsActive(),
                                                u.isEmailVerified(),
                                                u.getCompany() != null ? u.getCompany().getCompanyName() : null,
                                                u.getCreatedAt()))
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(items));
        }

        @PostMapping("/users/{userId}/toggle-status")
        @Operation(summary = "Toggle user active status")
        public ResponseEntity<ApiResponse<UserStatusResult>> toggleUserStatus(
                        @PathVariable Long userId,
                        @RequestBody(required = false) RejectionRequest request,
                        @AuthenticationPrincipal User admin) {

                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                boolean newStatus = !user.getIsActive();
                user.setIsActive(newStatus);
                userRepository.save(user);

                String action = newStatus ? "USER_ACTIVATED" : "USER_SUSPENDED";
                String reason = request != null ? request.reason() : "No reason provided";
                auditLogService.log(admin, action, "User", userId, reason, null, null);

                return ResponseEntity.ok(ApiResponse.success(new UserStatusResult(
                                userId, newStatus, newStatus ? "User activated" : "User suspended")));
        }

        // ============================================================
        // AUDIT LOGS
        // ============================================================

        @GetMapping("/audit-logs")
        @Operation(summary = "Get audit logs")
        public ResponseEntity<ApiResponse<List<AuditLogItem>>> getAuditLogs(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "50") int size,
                        @RequestParam(required = false) String actionType) {

                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
                List<AuditLog> logs = auditLogRepository.findAll(pageable).getContent();

                List<AuditLogItem> items = logs.stream()
                                .map(log -> new AuditLogItem(
                                                log.getId(),
                                                log.getActionType(),
                                                log.getEntityType(),
                                                log.getEntityId(),
                                                log.getDescription(),
                                                log.getUser() != null ? log.getUser().getName() : "System",
                                                log.getIpAddress(),
                                                log.getTimestamp()))
                                .toList();

                return ResponseEntity.ok(ApiResponse.success(items));
        }

        // ============================================================
        // DTOs
        // ============================================================

        public record EnterpriseOverview(
                        long totalCompanies,
                        long verifiedCompanies,
                        long pendingCompanies,
                        long pendingCompanyDocs,
                        long pendingOrderDocs,
                        long totalOrders,
                        long openDisputes,
                        long pendingDualControl,
                        long totalUsers,
                        LocalDateTime timestamp) {
        }

        public record ActivityItem(
                        Long id, String actionType, String entityType, Long entityId,
                        String description, String userName, LocalDateTime timestamp) {
        }

        public record PendingVerification(
                        Long documentId, Long companyId, String companyName,
                        String documentType, String documentTypeName, String filename,
                        String status, LocalDateTime uploadedAt) {
        }

        public record CompanyVerificationItem(
                        Long id, String companyName, String country, String tradeType,
                        String verificationStatus, Integer trustScore, int documentsVerified,
                        int documentsRequired, LocalDateTime createdAt) {
        }

        public record OrderDocumentQueue(
                        Long orderId, String orderNumber, String buyerCompany, String sellerCompany,
                        int documentsComplete, int documentsRequired, int documentsPending,
                        LocalDateTime createdAt) {
        }

        public record DualControlItem(
                        Long id, String operationType, String operationName, String referenceType,
                        Long referenceId, String firstApprover, LocalDateTime firstApprovedAt,
                        String notes, LocalDateTime expiresAt) {
        }

        public record DisputeItem(
                        Long id, String title, String raisedBy, String againstCompany,
                        String disputeType, String status, LocalDateTime createdAt, LocalDateTime resolvedAt) {
        }

        public record TrustScoreResult(
                        boolean applied, String message, int oldScore, int newScore) {
        }

        public record UserItem(
                        Long id, String name, String email, String role, Boolean active,
                        Boolean emailVerified, String companyName, LocalDateTime createdAt) {
        }

        public record UserStatusResult(Long userId, boolean active, String message) {
        }

        public record AuditLogItem(
                        Long id, String actionType, String entityType, Long entityId,
                        String description, String userName, String ipAddress, LocalDateTime timestamp) {
        }

        public record RejectionRequest(@NotNull String reason) {
        }

        public record ApprovalRequest(String notes) {
        }

        public record TrustScoreAdjustment(@NotNull Integer adjustment, @NotNull String reason) {
        }

        public record DisputeResolutionRequest(@NotNull String resolution, String notes) {
        }
}
