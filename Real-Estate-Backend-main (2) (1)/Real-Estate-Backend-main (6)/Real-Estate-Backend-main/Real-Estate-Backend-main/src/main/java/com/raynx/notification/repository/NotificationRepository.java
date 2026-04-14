package com.raynx.notification.repository;

import com.raynx.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserId(Long userId);

    Long countByUserIdAndIsReadFalse(Long userId);

    void deleteByUserId(Long userId);
}