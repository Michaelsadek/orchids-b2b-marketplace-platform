package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.AuditLog;
import com.tradehub.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findAllByUser(User user);

    List<AuditLog> findAllByActionType(String actionType);

    long countByActionTypeAndUser_EmailAndTimestampAfter(String actionType, String email,
            java.time.LocalDateTime timestamp);
}
