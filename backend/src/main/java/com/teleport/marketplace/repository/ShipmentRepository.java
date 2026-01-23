package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.EscrowTransaction;
import com.teleport.marketplace.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findByEscrow(EscrowTransaction escrow);

    java.util.List<Shipment> findByImporterId(Long importerId);

    java.util.List<Shipment> findByExporterId(Long exporterId);

    java.util.List<Shipment> findByShippingCompanyId(Long companyId);

    Optional<Shipment> findByTrackingNumber(String trackingNumber);
}
