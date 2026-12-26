
package com.nexora.controller;
import java.util.List;
import java.util.Map;
import com.nexora.dto.NotificationRequest;
import com.nexora.dto.NotificationResponse;
import com.nexora.entity.Notification;
import com.nexora.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(
            @Valid @RequestBody NotificationRequest request) {

        Notification notification = notificationService.createNotification(
                request.getRecipient(),
                request.getMessage()
        );

        NotificationResponse response = new NotificationResponse(notification);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotification(
            @PathVariable Long id) {

        Notification notification = notificationService.getNotification(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        return ResponseEntity.ok(new NotificationResponse(notification));
    }
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getAllNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }
        Page<NotificationResponse> notifications =
                notificationService.getAllNotifications(page, size)
                        .map(NotificationResponse::new);

        return ResponseEntity.ok(notifications);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<NotificationResponse> updateNotificationStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String status = request.get("status");

        Notification notification = notificationService
                .updateNotificationStatus(id, status)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        return ResponseEntity.ok(new NotificationResponse(notification));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<NotificationResponse> archiveNotification(
            @PathVariable Long id) {

        Notification notification = notificationService
                .archiveNotification(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"));

        return ResponseEntity.ok(new NotificationResponse(notification));
    }
}
