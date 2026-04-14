package com.raynx.notification.event;

import com.raynx.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    @EventListener
    public void handleNotificationEvent(NotificationEvent event) {

        notificationService.sendNotification(
                event.getUserId(),
                event.getTitle(),
                event.getMessage()
        );
    }
}