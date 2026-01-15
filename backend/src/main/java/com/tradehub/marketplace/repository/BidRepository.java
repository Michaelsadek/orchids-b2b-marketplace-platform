package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.Bid;
import com.tradehub.marketplace.entity.RFQ;
import com.tradehub.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findAllByRfq(RFQ rfq);
    List<Bid> findAllByBidder(User bidder);

    // ID-based convenience queries used by services
    List<Bid> findByRfqId(Long rfqId);
    List<Bid> findByBidderId(Long bidderId);
}
