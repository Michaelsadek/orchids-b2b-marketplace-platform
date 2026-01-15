package com.tradehub.marketplace.controller;

import com.stripe.exception.StripeException;
import com.tradehub.marketplace.entity.Bid;
import com.tradehub.marketplace.entity.EscrowTransaction;
import com.tradehub.marketplace.entity.RFQ;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.repository.BidRepository;
import com.tradehub.marketplace.repository.UserRepository;
import com.tradehub.marketplace.security.UserDetailsImpl;
import com.tradehub.marketplace.service.StripeEscrowService;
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
@Validated
@Tag(name = "Escrow", description = "Escrow and payment management APIs")
public class EscrowController {

    private final StripeEscrowService escrowService;
    private final UserRepository userRepository;
    private final BidRepository bidRepository;

    public EscrowController(StripeEscrowService escrowService,
            UserRepository userRepository,
            BidRepository bidRepository) {
        this.escrowService = escrowService;
        this.userRepository = userRepository;
        this.bidRepository = bidRepository;
    }

    @PostMapping("/initiate")
    @PreAuthorize("hasRole('IMPORTER')")
    @Operation(summary = "Initiate an escrow transaction for a bid")
    public ResponseEntity<?> initiateEscrow(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody Map<String, Long> request) {
        try {
            Long bidId = request.get("bidId");
            if (bidId == null)
                return ResponseEntity.badRequest().body("bidId is required");

            Bid bid = bidRepository.findById(bidId).orElseThrow(() -> new RuntimeException("Bid not found"));

            // Validate that the current user is the owner of the RFQ (the buyer)
            if (!bid.getRfq().getCreatedBy().getId().equals(userDetails.getId())) {
                return ResponseEntity.status(403).body("Only the RFQ owner can initiate escrow");
            }

            User buyer = userRepository.findById(userDetails.getId()).orElseThrow();
            RFQ rfq = bid.getRfq();
            User seller = bid.getBidder();

            EscrowTransaction transaction = escrowService.initiateEscrow(buyer, seller, rfq, bid,
                    bid.getOfferedPrice());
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
