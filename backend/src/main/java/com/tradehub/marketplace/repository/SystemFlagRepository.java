package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.SystemFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SystemFlagRepository extends JpaRepository<SystemFlag, Long> {
    Optional<SystemFlag> findByKey(String key);
}
