package com.booknest.notification.controller;

import com.booknest.notification.dto.NotificationDto;
import com.booknest.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification Service", description = "In-app notifications, read state and badge count APIs")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    @Operation(summary = "Send a notification to a user")
    public ResponseEntity<NotificationDto.NotificationResponse> send(
            @Valid @RequestBody NotificationDto.SendRequest request) {
        return new ResponseEntity<>(
                notificationService.sendNotification(request), HttpStatus.CREATED);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all notifications for a user")
    public ResponseEntity<List<NotificationDto.NotificationResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getByUser(userId));
    }

    @GetMapping("/user/{userId}/summary")
    @Operation(summary = "Get notifications with unread count badge")
    public ResponseEntity<NotificationDto.NotificationSummary> getSummary(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getSummary(userId));
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark a single notification as read")
    public ResponseEntity<Map<String, String>> markAsRead(
            @PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(Map.of("message", "Notification marked as read"));
    }

    @PatchMapping("/user/{userId}/read-all")
    @Operation(summary = "Mark all notifications as read for a user")
    public ResponseEntity<Map<String, String>> markAllRead(@PathVariable Long userId) {
        notificationService.markAllRead(userId);
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
    }

    @GetMapping("/user/{userId}/unread-count")
    @Operation(summary = "Get unread notification count (for badge)")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@PathVariable Long userId) {
        return ResponseEntity.ok(
                Map.of("unreadCount", notificationService.getUnreadCount(userId)));
    }

    @DeleteMapping("/{notificationId}")
    @Operation(summary = "Delete a notification")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long notificationId) {
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.ok(Map.of("message", "Notification deleted"));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Admin: Get all notifications")
    public ResponseEntity<List<NotificationDto.NotificationResponse>> getAll() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }
}
