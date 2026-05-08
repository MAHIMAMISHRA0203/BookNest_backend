package com.booknest.notification.service.impl;

import com.booknest.notification.dto.NotificationDto;
import com.booknest.notification.entity.Notification;
import com.booknest.notification.exception.BookNestException;
import com.booknest.notification.repository.NotificationRepository;
import com.booknest.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public NotificationDto.NotificationResponse sendNotification(
            NotificationDto.SendRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .message(request.getMessage())
                .isRead(false)
                .build();
        log.info("Sending notification to user {}: [{}] {}",
                request.getUserId(), request.getType(), request.getMessage());
        return mapToResponse(notificationRepository.save(notification));
    }

    @Override
    public List<NotificationDto.NotificationResponse> getByUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public NotificationDto.NotificationSummary getSummary(Long userId) {
        List<NotificationDto.NotificationResponse> notifications = getByUser(userId);
        Long unread = getUnreadCount(userId);
        return NotificationDto.NotificationSummary.builder()
                .notifications(notifications)
                .unreadCount(unread)
                .build();
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BookNestException(
                        "Notification not found: " + notificationId));
        n.setRead(true);
        notificationRepository.save(n);
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        List<Notification> unread = notificationRepository
                .findByUserIdAndIsRead(userId, false);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        if (!notificationRepository.existsById(notificationId)) {
            throw new BookNestException("Notification not found: " + notificationId);
        }
        notificationRepository.deleteById(notificationId);
    }

    @Override
    public List<NotificationDto.NotificationResponse> getAllNotifications() {
        return notificationRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private NotificationDto.NotificationResponse mapToResponse(Notification n) {
        return NotificationDto.NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .userId(n.getUserId())
                .type(n.getType())
                .message(n.getMessage())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
