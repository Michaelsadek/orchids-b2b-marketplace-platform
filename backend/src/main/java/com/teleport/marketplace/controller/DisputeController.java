package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.DisputeDTO;
import com.teleport.marketplace.entity.Dispute;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.service.DisputeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disputes")
@RequiredArgsConstructor
public class DisputeController {

    private final DisputeService disputeService;

    @GetMapping("/my")
    public ResponseEntity<List<DisputeDTO.DisputeResponse>> getMyDisputes(@CurrentUser User user) {
        return ResponseEntity.ok(disputeService.getMyDisputes(user.getId()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<DisputeDTO.DisputeResponse>> getAllDisputes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(disputeService.getAllDisputes(page, size));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<DisputeDTO.DisputeResponse>> getDisputesByStatus(
            @PathVariable Dispute.DisputeStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(disputeService.getDisputesByStatus(status, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessDispute(authentication, #id)")
    public ResponseEntity<DisputeDTO.DisputeResponse> getDisputeById(
            @PathVariable Long id,
            @CurrentUser User user) {
        return ResponseEntity.ok(disputeService.getDisputeById(id, user.getId()));
    }

    @PostMapping
    public ResponseEntity<DisputeDTO.DisputeResponse> createDispute(
            @Valid @RequestBody DisputeDTO.CreateDisputeRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(disputeService.createDispute(request, user));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DisputeDTO.DisputeResponse> updateDisputeStatus(
            @PathVariable Long id,
            @Valid @RequestBody DisputeDTO.UpdateDisputeStatusRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(disputeService.updateDisputeStatus(id, request, user));
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DisputeDTO.DisputeResponse> resolveDispute(
            @PathVariable Long id,
            @Valid @RequestBody DisputeDTO.ResolveDisputeRequest request,
            @CurrentUser User admin) {
        return ResponseEntity.ok(disputeService.resolveDispute(id, request, admin));
    }

    @GetMapping("/{disputeId}/messages")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessDispute(authentication, #disputeId)")
    public ResponseEntity<List<DisputeDTO.DisputeMessageDTO>> getDisputeMessages(@PathVariable Long disputeId) {
        return ResponseEntity.ok(disputeService.getDisputeMessages(disputeId));
    }

    @PostMapping("/{disputeId}/messages")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessDispute(authentication, #disputeId)")
    public ResponseEntity<DisputeDTO.DisputeMessageDTO> sendMessage(
            @PathVariable Long disputeId,
            @Valid @RequestBody DisputeDTO.SendDisputeMessageRequest request,
            @CurrentUser User user) {
        boolean isAdmin = user.getRole().name().equals("ADMIN");
        return ResponseEntity.ok(disputeService.sendMessage(disputeId, request, user, isAdmin));
    }

    @GetMapping("/{disputeId}/files")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessDispute(authentication, #disputeId)")
    public ResponseEntity<List<DisputeDTO.DisputeFileDTO>> getDisputeFiles(@PathVariable Long disputeId) {
        return ResponseEntity.ok(disputeService.getDisputeFiles(disputeId));
    }

    @PostMapping("/{disputeId}/files")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessDispute(authentication, #disputeId)")
    public ResponseEntity<DisputeDTO.DisputeFileDTO> uploadFile(
            @PathVariable Long disputeId,
            @Valid @RequestBody DisputeDTO.UploadDisputeFileRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(disputeService.uploadFile(disputeId, request, user));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DisputeDTO.DisputeSummary> getDisputeSummary() {
        return ResponseEntity.ok(disputeService.getDisputeSummary());
    }
}
