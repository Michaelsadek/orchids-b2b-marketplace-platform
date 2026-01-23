package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.RFQBid;
import com.teleport.marketplace.entity.RFQ;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.VerificationStatus;
import com.teleport.marketplace.repository.RFQBidRepository;
import com.teleport.marketplace.repository.RFQRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SuppressWarnings({ "unused", "null" })
@Service
public class BidService {
    @Autowired
    private RFQBidRepository bidRepository;

    @Autowired
    private RFQRepository rfqRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public RFQBid placeBid(User bidder, Long rfqId, RFQBid bid) {
        if (bidder.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new RuntimeException("User must be verified to place bids");
        }

        RFQ rfq = rfqRepository.findById(rfqId)
                .orElseThrow(() -> new RuntimeException("RFQ not found"));

        if (rfq.getStatus() != RFQ.RfqStatus.OPEN) {
            throw new RuntimeException("RFQ is no longer open for bidding");
        }

        bid.setExporter(bidder);
        bid.setRfq(rfq);
        bid.setStatus(RFQBid.BidStatus.PENDING);
        RFQBid saved = bidRepository.save(bid);

        auditLogService.log(bidder, "BID_PLACED", "RFQBid", saved.getId(), "User placed a bid on RFQ: " + rfqId, null,
                null);
        return saved;
    }

    @Transactional
    public void acceptBid(Long bidId, User creator) {
        RFQBid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new RuntimeException("Bid not found"));

        if (!bid.getRfq().getCreator().getId().equals(creator.getId())) {
            throw new RuntimeException("Only the RFQ creator can accept bids");
        }

        bid.setStatus(RFQBid.BidStatus.ACCEPTED);
        bid.getRfq().setStatus(RFQ.RfqStatus.AWARDED);

        bidRepository.save(bid);
        rfqRepository.save(bid.getRfq());

        auditLogService.log(creator, "BID_ACCEPTED", "RFQBid", bid.getId(), "RFQ creator accepted the bid", null, null);
    }

    public List<RFQBid> getBidsForRFQ(Long rfqId) {
        return bidRepository.findByRfqId(rfqId);
    }
}
