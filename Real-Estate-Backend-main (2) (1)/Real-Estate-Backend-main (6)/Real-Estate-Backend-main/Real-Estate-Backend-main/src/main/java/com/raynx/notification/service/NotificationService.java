package com.raynx.notification.service;

import com.raynx.notification.dto.NotificationResponse;

import java.util.List;

public interface NotificationService {

    void sendNotification(Long userId, String title, String message);

    List<NotificationResponse> getUserNotifications(Long userId);

    void markAsRead(Long id);

    void markAllAsRead(Long userId);

    Long getUnreadCount(Long userId);

    void deleteNotification(Long id);

    void clearAll(Long userId);
}