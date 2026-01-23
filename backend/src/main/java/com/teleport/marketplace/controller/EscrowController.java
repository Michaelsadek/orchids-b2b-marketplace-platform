package com.teleport.marketplace.controller;

import com.stripe.exception.StripeException;
import com.teleport.marketplace.entity.EscrowTransaction;
import com.teleport.marketplace.entity.RFQ;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.RFQBid;
import com.teleport.marketplace.repository.RFQBidRepository;
import com.teleport.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.StripeEscrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/escrow")
@RequiredArgsConstructor
@Validated
@Tag(name = "Escrow", description = "Escrow and payment management APIs")
public class EscrowController {

    private final StripeEscrowService escrowService;
    private final UserRepository userRepository;
    private final RFQBidRepository bidRepository;

    @PostMapping("/initiate")
    @PreAuthorize("hasRole('IMPORTER')")
    @Operation(summary = "Initiate an escrow transaction for a bid")
    public ResponseEntity<?> initiateEscrow(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody Map<String, Long> request) {
        try {
            Long bidId = request.get("bidId");
            if (bidId == null)
                return ResponseEntity.badRequest().body("bidId is required");

            RFQBid bid = bidRepository.findById(bidId).orElseThrow(() -> new RuntimeException("Bid not found"));

            // Validate that the current user is the owner of the RFQ (the buyer)
            if (!bid.getRfq().getCreatedBy().getId().equals(userDetails.getId())) {
                return ResponseEntity.status(403).body("Only the RFQ owner can initiate escrow");
            }

            User buyer = userRepository.findById(userDetails.getId()).orElseThrow();
            RFQ rfq = bid.getRfq();
            User seller = bid.getExporter();

            EscrowTransaction transaction = escrowService.initiateEscrow(buyer, seller, rfq, bid,
                    bid.getPrice());
            return ResponseEntity.ok(transaction);
        } catch (StripeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/release")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessEscrow(authentication, #id)")
    @Operation(summary = "Release funds from escrow (Buyer/Admin only)")
    public ResponseEntity<?> releaseFunds(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        try {
            // Evaluator validates access (Buyer or Admin)
            escrowService.releaseFunds(id);
            return ResponseEntity.ok("Funds released successfully");
        } catch (StripeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
