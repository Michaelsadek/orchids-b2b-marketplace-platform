package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.ShippingRoute;
import com.teleport.marketplace.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShippingRouteRepository extends JpaRepository<ShippingRoute, Long> {
    List<ShippingRoute> findByCompanyId(Long companyId);
    List<ShippingRoute> findByCompanyIdAndIsActiveTrue(Long companyId);
    List<ShippingRoute> findByOriginAndDestination(String origin, String destination);
    List<ShippingRoute> findByOriginAndDestinationAndMode(String origin, String destination, Shipment.ShippingMode mode);
    List<ShippingRoute> findByIsActiveTrue();
}
