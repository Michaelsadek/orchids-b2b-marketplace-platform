package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.UnclaimedCargo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UnclaimedCargoRepository extends JpaRepository<UnclaimedCargo, Long> {
    List<UnclaimedCargo> findByShippingCompanyId(Long companyId);
    Page<UnclaimedCargo> findByIsSoldFalse(Pageable pageable);
    Page<UnclaimedCargo> findByShippingCompanyIdAndIsSoldFalse(Long companyId, Pageable pageable);
    
    @Query("SELECT u FROM UnclaimedCargo u WHERE u.isSold = false AND " +
           "(:category IS NULL OR u.category = :category)")
    Page<UnclaimedCargo> searchCargo(String category, Pageable pageable);
    
    long countByShippingCompanyIdAndIsSoldFalse(Long companyId);
}
