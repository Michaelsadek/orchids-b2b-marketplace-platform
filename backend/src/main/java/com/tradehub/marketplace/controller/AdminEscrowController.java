package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.EscrowDTO;
import com.tradehub.marketplace.entity.EscrowPayment;
import com.tradehub.marketplace.repository.EscrowPaymentRepository;
import com.tradehub.marketplace.service.EscrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminEscrowController {

    private final EscrowPaymentRepository escrowPaymentRepository;
    private final EscrowService escrowService;

    @GetMapping("/escrow")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<EscrowDTO.EscrowPaymentDTO>> getAllEscrows(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        Page<EscrowPayment> escrows = escrowPaymentRepository.findAll(PageRequest.of(page, size));
        return ResponseEntity.ok(escrows.map(escrowService::mapToDTO));
    }

    @GetMapping("/disputes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<EscrowDTO.EscrowPaymentDTO>> getDisputedEscrows(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        Page<EscrowPayment> disputes = escrowPaymentRepository.findByStatus(
                EscrowPayment.EscrowStatus.DISPUTED, PageRequest.of(page, size));
        return ResponseEntity.ok(disputes.map(escrowService::mapToDTO));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        long totalEscrows = escrowPaymentRepository.count();
        long activeDisputes = escrowPaymentRepository.countByStatus(EscrowPayment.EscrowStatus.DISPUTED);
        
        return ResponseEntity.ok(Map.of(
            "totalEscrows", totalEscrows,
            "activeDisputes", activeDisputes
        ));
    }
}
