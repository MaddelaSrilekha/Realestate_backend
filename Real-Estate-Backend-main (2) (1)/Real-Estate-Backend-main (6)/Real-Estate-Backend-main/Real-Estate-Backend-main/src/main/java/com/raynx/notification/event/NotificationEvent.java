
package com.raynx.notification.event;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotificationEvent {

    private Long userId;

    private String title;

    private String message;
}