package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    Page<Notification> findByUserId(Long userId, Pageable pageable);
    
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.isRead = false")
    long countUnreadByUserId(@Param("userId") Long userId);
    
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.user.id = :userId AND n.isRead = false")
    int markAllAsReadByUserId(@Param("userId") Long userId);
    
    List<Notification> findByNotificationTypeAndIsReadFalse(Notification.NotificationType notificationType);
    
    @Query("SELECT n FROM Notification n WHERE n.relatedTo = :relatedTo AND n.relatedId = :relatedId")
    List<Notification> findByRelatedEntity(@Param("relatedTo") Notification.RelatedToType relatedTo, @Param("relatedId") Long relatedId);
    
    List<Notification> findByUserIdAndPriorityOrderByCreatedAtDesc(Long userId, Notification.Priority priority);
    
    @Query("SELECT n FROM Notification n WHERE n.isEmailSent = false AND n.priority IN ('HIGH', 'URGENT')")
    List<Notification> findPendingHighPriorityEmails();
}
