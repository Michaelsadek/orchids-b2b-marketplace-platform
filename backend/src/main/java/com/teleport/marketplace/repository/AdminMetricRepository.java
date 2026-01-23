package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.AdminMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AdminMetricRepository extends JpaRepository<AdminMetric, Long> {
    List<AdminMetric> findByNameAndTimestampBetween(String name, LocalDateTime start, LocalDateTime end);

    List<AdminMetric> findByNameOrderByTimestampDesc(String name);
}
