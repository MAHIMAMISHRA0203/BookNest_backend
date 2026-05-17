package com.booknest.notification.messaging;

import com.booknest.notification.config.RabbitMqConfig;
import com.booknest.notification.dto.NotificationDto;
import com.booknest.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMqConfig.ORDER_QUEUE)
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("Received order event for orderId={}, userId={}", event.getOrderId(), event.getUserId());
        notificationService.sendNotification(NotificationDto.SendRequest.builder()
                .userId(event.getUserId())
                .type("ORDER_PLACED")
                .message(event.getMessage())
                .recipientEmail(event.getUserEmail())
                .orderId(event.getOrderId())
                .build());
    }
}
