package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.ShipmentMilestone;
import com.teleport.marketplace.entity.ShipmentMilestone.MilestoneStatus;
import com.teleport.marketplace.entity.ShipmentMilestone.MilestoneType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ShipmentMilestone entity.
 */
@Repository
public interface ShipmentMilestoneRepository extends JpaRepository<ShipmentMilestone, Long> {

    List<ShipmentMilestone> findByShipmentIdOrderByMilestoneTypeAsc(Long shipmentId);

    List<ShipmentMilestone> findByOrderIdOrderByMilestoneTypeAsc(Long orderId);

    Optional<ShipmentMilestone> findByShipmentIdAndMilestoneType(Long shipmentId, MilestoneType milestoneType);

    List<ShipmentMilestone> findByShipmentIdAndStatus(Long shipmentId, MilestoneStatus status);

    @Query("SELECT sm FROM ShipmentMilestone sm WHERE sm.shipment.id = :shipmentId " +
            "AND sm.status = 'COMPLETED' ORDER BY sm.milestoneType")
    List<ShipmentMilestone> findCompletedMilestones(@Param("shipmentId") Long shipmentId);

    @Query("SELECT sm FROM ShipmentMilestone sm WHERE sm.shipment.id = :shipmentId " +
            "AND sm.status = 'PENDING' ORDER BY sm.milestoneType ASC")
    List<ShipmentMilestone> findPendingMilestones(@Param("shipmentId") Long shipmentId);

    @Query("SELECT sm FROM ShipmentMilestone sm WHERE sm.shipment.id = :shipmentId " +
            "AND sm.escrowReleased = true")
    List<ShipmentMilestone> findMilestonesWithEscrowReleased(@Param("shipmentId") Long shipmentId);

    @Query("SELECT SUM(sm.escrowReleasePercentage) FROM ShipmentMilestone sm " +
            "WHERE sm.shipment.id = :shipmentId AND sm.escrowReleased = true")
    java.math.BigDecimal getTotalEscrowReleasedPercentage(@Param("shipmentId") Long shipmentId);

    @Query("SELECT COUNT(sm) FROM ShipmentMilestone sm WHERE sm.shipment.id = :shipmentId " +
            "AND sm.status = 'COMPLETED'")
    long countCompletedMilestones(@Param("shipmentId") Long shipmentId);

    @Query("SELECT COUNT(sm) FROM ShipmentMilestone sm WHERE sm.shipment.id = :shipmentId")
    long countTotalMilestones(@Param("shipmentId") Long shipmentId);
}
