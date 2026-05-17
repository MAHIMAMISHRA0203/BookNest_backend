package com.booknest.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class NotificationDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SendRequest {
        @NotNull  private Long userId;
        @NotBlank private String type;
        @NotBlank private String message;
        private String recipientEmail;
        private Long orderId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class NotificationResponse {
        private Long notificationId;
        private Long userId;
        private String type;
        private String message;
        private boolean isRead;
        private LocalDateTime createdAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UnreadCountResponse {
        private Long userId;
        private Long unreadCount;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class NotificationSummary {
        private List<NotificationResponse> notifications;
        private Long unreadCount;
    }
}
