package com.booknest.notification.repository;

import com.booknest.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Notification> findByUserIdAndIsRead(Long userId, boolean isRead);
    Long countByUserIdAndIsRead(Long userId, boolean isRead);
    List<Notification> findByType(String type);
    void deleteByNotificationId(Long notificationId);
}
