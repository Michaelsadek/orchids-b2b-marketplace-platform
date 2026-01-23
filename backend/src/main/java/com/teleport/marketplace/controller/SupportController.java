package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.dto.PageResponse;
import com.teleport.marketplace.entity.AuditLog;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.AuditLogRepository;
import com.teleport.marketplace.repository.UserRepository;
import com.teleport.marketplace.security.RateLimit;
import com.teleport.marketplace.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Support / Compliance Controller
 * 
 * This controller provides READ-ONLY access to platform data for:
 * - Customer Support representatives
 * - Compliance officers
 * 
 * Security: Requires SUPPORT or ADMIN role
 * All actions are audit-logged for accountability
 */
@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Support", description = "Customer Support and Compliance APIs")
@PreAuthorize("hasAnyRole('SUPPORT', 'ADMIN')")
public class SupportController {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditLogService auditLogService;

    private static final int MAX_PAGE_SIZE = 100;

    // ==================== USER LOOKUP (READ-ONLY) ====================

    @GetMapping("/users/search")
    @RateLimit(limit = 30, windowSeconds = 60)
    @Operation(summary = "Search users by email or name (Support read-only)")
    public ResponseEntity<ApiResponse<List<UserSummaryDTO>>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit,
            @AuthenticationPrincipal User supportUser) {

        // Sanitize query
        if (query == null || query.length() < 3 || query.length() > 100) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Query must be between 3 and 100 characters"));
        }

        // Log this lookup for audit trail
        auditLogService.logAuditEvent(
                AuditLog.AuditAction.VIEW,
                "UserSearch",
                null,
                "Support user searched: " + query.substring(0, Math.min(query.length(), 20)) + "...",
                true);

        List<User> users = userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                query, query, PageRequest.of(0, limit));

        List<UserSummaryDTO> summaries = users.stream()
                .map(this::toUserSummary)
                .toList();

        return ResponseEntity.ok(ApiResponse.success(summaries));
    }

    @GetMapping("/users/{userId}")
    @RateLimit(limit = 20, windowSeconds = 60)
    @Operation(summary = "Get user details for support (sanitized, no password)")
    public ResponseEntity<ApiResponse<UserSupportDTO>> getUserDetails(
            @PathVariable Long userId,
            @AuthenticationPrincipal User supportUser) {

        User user = userRepository.findById(userId)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        // Audit log the lookup
        auditLogService.logAuditEvent(
                AuditLog.AuditAction.VIEW,
                "User",
                userId,
                "Support viewed user details",
                true);

        return ResponseEntity.ok(ApiResponse.success(toUserSupportDTO(user)));
    }

    // ==================== AUDIT LOG ACCESS ====================

    @GetMapping("/audit-logs")
    @RateLimit(limit = 20, windowSeconds = 60)
    @Operation(summary = "View audit logs (paginated)")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogDTO>>> getAuditLogs(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal User supportUser) {

        size = Math.min(size, MAX_PAGE_SIZE);

        Page<AuditLog> auditLogs;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));

        if (actionType != null && userId != null) {
            auditLogs = auditLogRepository.findByActionTypeAndUserId(actionType, userId, pageRequest);
        } else if (actionType != null) {
            auditLogs = auditLogRepository.findByActionType(actionType, pageRequest);
        } else if (userId != null) {
            auditLogs = auditLogRepository.findByUserId(userId, pageRequest);
        } else {
            auditLogs = auditLogRepository.findAll(pageRequest);
        }

        PageResponse<AuditLogDTO> response = PageResponse.<AuditLogDTO>builder()
                .content(auditLogs.getContent().stream().map(this::toAuditLogDTO).toList())
                .page(auditLogs.getNumber())
                .size(auditLogs.getSize())
                .totalElements(auditLogs.getTotalElements())
                .totalPages(auditLogs.getTotalPages())
                .last(auditLogs.isLast())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/audit-logs/user/{userId}")
    @RateLimit(limit = 20, windowSeconds = 60)
    @Operation(summary = "Get audit trail for specific user")
    public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getUserAuditTrail(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "50") @Min(1) @Max(200) int limit,
            @AuthenticationPrincipal User supportUser) {

        List<AuditLog> logs = auditLogRepository.findByUserIdOrderByTimestampDesc(
                userId, PageRequest.of(0, limit));

        // Log that support viewed user's audit trail
        auditLogService.logAuditEvent(
                AuditLog.AuditAction.VIEW,
                "UserAuditTrail",
                userId,
                "Support viewed user's audit trail",
                true);

        return ResponseEntity.ok(ApiResponse.success(
                logs.stream().map(this::toAuditLogDTO).toList()));
    }

    // ==================== COMPLIANCE DASHBOARDS ====================

    @GetMapping("/metrics/security")
    @RateLimit(limit = 10, windowSeconds = 60)
    @Operation(summary = "Get security metrics for compliance dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSecurityMetrics(
            @AuthenticationPrincipal User supportUser) {

        // Count recent security events
        long failedLogins = auditLogRepository.countByActionTypeAndTimestampAfter(
                "LOGIN_FAILURE",
                java.time.LocalDateTime.now().minusHours(24));

        long suspiciousActivity = auditLogRepository.countByActionTypeAndTimestampAfter(
                "SUSPICIOUS_ACTIVITY",
                java.time.LocalDateTime.now().minusHours(24));

        long unauthorizedAttempts = auditLogRepository.countByActionTypeAndTimestampAfter(
                "UNAUTHORIZED_ACCESS_ATTEMPT",
                java.time.LocalDateTime.now().minusHours(24));

        Map<String, Object> metrics = Map.of(
                "failedLoginsLast24h", failedLogins,
                "suspiciousActivityLast24h", suspiciousActivity,
                "unauthorizedAttemptsLast24h", unauthorizedAttempts,
                "generatedAt", java.time.LocalDateTime.now().toString());

        return ResponseEntity.ok(ApiResponse.success(metrics));
    }

    // ==================== DTOs ====================

    public record UserSummaryDTO(
            Long id,
            String name,
            String email,
            String role,
            boolean isActive,
            String verificationStatus) {
    }

    public record UserSupportDTO(
            Long id,
            String name,
            String email,
            String role,
            boolean isActive,
            boolean emailVerified,
            String verificationStatus,
            Integer riskScore,
            java.time.LocalDateTime createdAt,
            java.time.LocalDateTime lastLoginAt,
            Long companyId) {
    }

    public record AuditLogDTO(
            Long id,
            Long userId,
            String actionType,
            String entityType,
            Long entityId,
            String description,
            String ipAddress,
            java.time.LocalDateTime timestamp) {
    }

    // ==================== MAPPERS ====================

    private UserSummaryDTO toUserSummary(User user) {
        return new UserSummaryDTO(
                user.getId(),
                user.getName(),
                maskEmail(user.getEmail()),
                user.getRole().name(),
                user.isActive(),
                user.getVerificationStatus() != null ? user.getVerificationStatus().name() : "UNKNOWN");
    }

    private UserSupportDTO toUserSupportDTO(User user) {
        return new UserSupportDTO(
                user.getId(),
                user.getName(),
                user.getEmail(), // Full email for support
                user.getRole().name(),
                user.isActive(),
                user.isEmailVerified(),
                user.getVerificationStatus() != null ? user.getVerificationStatus().name() : "UNKNOWN",
                user.getRiskScore(),
                user.getCreatedAt(),
                user.getLastLoginAt(),
                user.getCompany() != null ? user.getCompany().getId() : null);
    }

    private AuditLogDTO toAuditLogDTO(AuditLog log) {
        return new AuditLogDTO(
                log.getId(),
                log.getUser() != null ? log.getUser().getId() : null,
                log.getActionType(),
                log.getEntityType(),
                log.getEntityId(),
                log.getDescription(),
                log.getIpAddress(),
                log.getTimestamp());
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.split("@");
        String local = parts[0];
        if (local.length() <= 2) {
            return "**@" + parts[1];
        }
        return local.charAt(0) + "***" + local.charAt(local.length() - 1) + "@" + parts[1];
    }
}
