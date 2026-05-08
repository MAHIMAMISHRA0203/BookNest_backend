package com.booknest.notification.service;

import com.booknest.notification.dto.NotificationDto;
import java.util.List;

public interface NotificationService {
    NotificationDto.NotificationResponse sendNotification(NotificationDto.SendRequest request);
    List<NotificationDto.NotificationResponse> getByUser(Long userId);
    NotificationDto.NotificationSummary getSummary(Long userId);
    void markAsRead(Long notificationId);
    void markAllRead(Long userId);
    Long getUnreadCount(Long userId);
    void deleteNotification(Long notificationId);
    List<NotificationDto.NotificationResponse> getAllNotifications();
}
