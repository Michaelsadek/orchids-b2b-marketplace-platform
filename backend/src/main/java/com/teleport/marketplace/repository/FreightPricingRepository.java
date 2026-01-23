package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.FreightPricing;
import com.teleport.marketplace.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FreightPricingRepository extends JpaRepository<FreightPricing, Long> {
    List<FreightPricing> findByCompanyId(Long companyId);
    List<FreightPricing> findByCompanyIdAndMode(Long companyId, Shipment.ShippingMode mode);
    Optional<FreightPricing> findByRouteId(Long routeId);
    List<FreightPricing> findByMode(Shipment.ShippingMode mode);
}
