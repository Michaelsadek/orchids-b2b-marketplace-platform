package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.RFQ;
import com.tradehub.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RFQRepository extends JpaRepository<RFQ, Long> {
    List<RFQ> findAllByCreator(User creator);

    List<RFQ> findAllByStatus(RFQ.RfqStatus status);

    org.springframework.data.domain.Page<RFQ> findAllByStatus(RFQ.RfqStatus status,
            org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<RFQ> findAllByCreatorId(Long creatorId,
            org.springframework.data.domain.Pageable pageable);

    List<RFQ> findAllByProductCategory(String productCategory);
}
