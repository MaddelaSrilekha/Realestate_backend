package com.raynx.notification.controller;

import com.raynx.notification.dto.NotificationResponse;
import com.raynx.notification.service.NotificationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public void sendNotification(@RequestBody SendNotificationRequest request) {

        notificationService.sendNotification(
                request.getUserId(),
                request.getTitle(),
                request.getMessage()
        );
    }

    @GetMapping("/{userId}")
    public List<NotificationResponse> getNotifications(@PathVariable Long userId) {

        return notificationService.getUserNotifications(userId);
    }

    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {

        notificationService.markAsRead(id);
    }

    @PutMapping("/read-all")
    public void markAllAsRead(@RequestParam Long userId) {

        notificationService.markAllAsRead(userId);
    }

    @GetMapping("/unread-count")
    public Long getUnreadCount(@RequestParam Long userId) {

        return notificationService.getUnreadCount(userId);
    }

    @DeleteMapping("/{id}")
    public void deleteNotification(@PathVariable Long id) {

        notificationService.deleteNotification(id);
    }

    @DeleteMapping("/clear-all")
    public void clearAll(@RequestParam Long userId) {

        notificationService.clearAll(userId);
    }

    @Data
    public static class SendNotificationRequest {

        private Long userId;
        private String title;
        private String message;
    }
}