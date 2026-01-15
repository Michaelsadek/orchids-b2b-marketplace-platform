package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.Bid;
import com.tradehub.marketplace.entity.RFQ;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.entity.VerificationStatus;
import com.tradehub.marketplace.repository.BidRepository;
import com.tradehub.marketplace.repository.RFQRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BidService {
    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private RFQRepository rfqRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public Bid placeBid(User bidder, Long rfqId, Bid bid) {
        if (bidder.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new RuntimeException("User must be verified to place bids");
        }

        RFQ rfq = rfqRepository.findById(rfqId)
                .orElseThrow(() -> new RuntimeException("RFQ not found"));

        if (rfq.getStatus() != RFQ.RfqStatus.OPEN) {
            throw new RuntimeException("RFQ is no longer open for bidding");
        }

        bid.setBidder(bidder);
        bid.setRfq(rfq);
        bid.setStatus(Bid.BidStatus.PENDING);
        Bid saved = bidRepository.save(bid);

        auditLogService.log(bidder, "BID_PLACED", "BID", saved.getId(), "User placed a bid on RFQ: " + rfqId, null, null);
        return saved;
    }

    @Transactional
    public void acceptBid(Long bidId, User creator) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new RuntimeException("Bid not found"));

        if (!bid.getRfq().getCreator().getId().equals(creator.getId())) {
            throw new RuntimeException("Only the RFQ creator can accept bids");
        }

        bid.setStatus(Bid.BidStatus.ACCEPTED);
        bid.getRfq().setStatus(RFQ.RfqStatus.CLOSED);

        bidRepository.save(bid);
        rfqRepository.save(bid.getRfq());

        auditLogService.log(creator, "BID_ACCEPTED", "BID", bid.getId(), "RFQ creator accepted the bid", null, null);
    }

    public List<Bid> getBidsForRFQ(Long rfqId) {
        RFQ rfq = rfqRepository.findById(rfqId)
                .orElseThrow(() -> new RuntimeException("RFQ not found"));
        return bidRepository.findAllByRfq(rfq);
    }
}
