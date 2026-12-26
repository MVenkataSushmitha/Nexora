
package com.nexora.dto;

import com.nexora.entity.Notification;
import java.time.LocalDateTime;

public class NotificationResponse {

    private Long id;
    private String recipient;
    private String status;
    private LocalDateTime createdAt;

    public NotificationResponse(Notification notification) {
        this.id = notification.getId();
        this.recipient = notification.getRecipient();
        this.status = notification.getStatus();
        this.createdAt = notification.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
