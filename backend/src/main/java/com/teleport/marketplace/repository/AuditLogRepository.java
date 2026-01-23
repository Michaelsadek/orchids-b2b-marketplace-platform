package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.AuditLog;
import com.teleport.marketplace.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findAllByUser(User user);

    List<AuditLog> findAllByActionType(String actionType);

    long countByActionTypeAndUser_EmailAndTimestampAfter(String actionType, String email,
            LocalDateTime timestamp);

    // Support controller paginated queries
    Page<AuditLog> findByActionType(String actionType, Pageable pageable);

    Page<AuditLog> findByUserId(Long userId, Pageable pageable);

    Page<AuditLog> findByActionTypeAndUserId(String actionType, Long userId, Pageable pageable);

    List<AuditLog> findByUserIdOrderByTimestampDesc(Long userId, Pageable pageable);

    // Security metrics
    long countByActionTypeAndTimestampAfter(String actionType, LocalDateTime timestamp);
}
