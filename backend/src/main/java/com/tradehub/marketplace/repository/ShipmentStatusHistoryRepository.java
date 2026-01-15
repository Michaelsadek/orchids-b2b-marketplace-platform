package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.ShipmentStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentStatusHistoryRepository extends JpaRepository<ShipmentStatusHistory, Long> {
    
    List<ShipmentStatusHistory> findByShipmentIdOrderByTimestampAsc(Long shipmentId);
    
    List<ShipmentStatusHistory> findByShipmentIdOrderByTimestampDesc(Long shipmentId);
    
    List<ShipmentStatusHistory> findByMilestone(ShipmentStatusHistory.ShipmentMilestone milestone);
}
