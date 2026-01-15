package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.NotificationDTO;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.security.CurrentUser;
import com.tradehub.marketplace.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @GetMapping
    public ResponseEntity<NotificationDTO.NotificationListResponse> getNotifications(
            @CurrentUser User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(notificationService.getNotifications(user.getId(), page, size));
    }
    
    @GetMapping("/unread")
    public ResponseEntity<List<NotificationDTO.NotificationResponse>> getUnreadNotifications(@CurrentUser User user) {
        return ResponseEntity.ok(notificationService.getUnreadNotifications(user.getId()));
    }
    
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@CurrentUser User user) {
        long count = notificationService.getUnreadCount(user.getId());
        return ResponseEntity.ok(Map.of("count", count));
    }
    
    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, @CurrentUser User user) {
        notificationService.markAsRead(id, user.getId());
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@CurrentUser User user) {
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.ok().build();
    }
}
