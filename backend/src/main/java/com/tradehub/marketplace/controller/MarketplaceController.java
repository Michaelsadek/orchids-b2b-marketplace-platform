package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.entity.Bid;
import com.tradehub.marketplace.entity.RFQ;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.repository.UserRepository;
import com.tradehub.marketplace.security.UserDetailsImpl;
import com.tradehub.marketplace.service.BidService;
import com.tradehub.marketplace.service.RFQService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marketplace")
public class MarketplaceController {
    @Autowired
    private RFQService rfqService;

    @Autowired
    private BidService bidService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/rfqs")
    public List<RFQ> getOpenRFQs() {
        return rfqService.getAllOpenRFQs();
    }

    @PostMapping("/rfqs")
    public ResponseEntity<?> createRFQ(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody RFQ rfq) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        return ResponseEntity.ok(rfqService.createRFQ(user, rfq));
    }

    @PostMapping("/rfqs/{id}/bids")
    public ResponseEntity<?> placeBid(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id, @RequestBody Bid bid) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        return ResponseEntity.ok(bidService.placeBid(user, id, bid));
    }

    @GetMapping("/rfqs/{id}/bids")
    public List<Bid> getBids(@PathVariable Long id) {
        return bidService.getBidsForRFQ(id);
    }

    @PostMapping("/bids/{id}/accept")
    public ResponseEntity<?> acceptBid(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        bidService.acceptBid(id, user);
        return ResponseEntity.ok("Bid accepted successfully");
    }
}
