package com.booknest.notification.service;

import com.booknest.notification.client.OrderServiceClient;
import com.booknest.notification.dto.NotificationDto;
import com.booknest.notification.entity.Notification;
import com.booknest.notification.exception.BookNestException;
import com.booknest.notification.repository.NotificationRepository;
import com.booknest.notification.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private JavaMailSender mailSender;
    @Mock
    private OrderServiceClient orderServiceClient;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @Test
    void sendNotificationPersistsAndSendsEmail() {
        ReflectionTestUtils.setField(notificationService, "fromEmail", "noreply@booknest.com");
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));
        when(orderServiceClient.fetchOrderSummary(11L)).thenReturn(null);

        NotificationDto.SendRequest req = NotificationDto.SendRequest.builder()
                .userId(1L).type("ORDER").message("Placed").recipientEmail("u@example.com").orderId(11L).build();

        NotificationDto.NotificationResponse response = notificationService.sendNotification(req);
        assertEquals(1L, response.getUserId());
        verify(mailSender, times(1)).send(any(org.springframework.mail.SimpleMailMessage.class));
    }

    @Test
    void markAsReadThrowsWhenMissing() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BookNestException.class, () -> notificationService.markAsRead(99L));
    }

    @Test
    void summaryAndUnreadCountWork() {
        Notification n = Notification.builder().notificationId(1L).userId(5L).type("X").message("M").build();
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(5L)).thenReturn(List.of(n));
        when(notificationRepository.countByUserIdAndIsRead(5L, false)).thenReturn(1L);

        NotificationDto.NotificationSummary summary = notificationService.getSummary(5L);
        assertEquals(1L, summary.getUnreadCount());
        assertEquals(1, summary.getNotifications().size());
    }
}
