package com.nexora.service;

import com.nexora.entity.Notification;
import com.nexora.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(String recipient, String message) {
        Notification notification = new Notification(recipient, message);
        return notificationRepository.save(notification);
    }

    public Optional<Notification> getNotification(Long id) {
        return notificationRepository.findById(id);
    }

    public Page<Notification> getAllNotifications(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );
        return notificationRepository.findByArchivedFalse(pageable);
    }

    public Optional<Notification> updateNotificationStatus(
            Long id, String status) {

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        Optional<Notification> optionalNotification =
                notificationRepository.findById(id);

        if (optionalNotification.isEmpty()) {
            return Optional.empty();
        }

        Notification notification = optionalNotification.get();

        if (notification.isArchived()) {
            throw new IllegalArgumentException(
                    "Cannot update an archived notification");
        }

        Set<String> allowedTransitions = switch (notification.getStatus()) {
            case "PENDING" -> Set.of("PROCESSING");
            case "PROCESSING" -> Set.of("SENT", "FAILED");
            case "FAILED" -> Set.of("PENDING");
            case "SENT" -> Set.of();
            default -> Set.of();
        };

        if (!allowedTransitions.contains(status)) {
            throw new IllegalArgumentException(
                    "Invalid status transition: "
                            + notification.getStatus() + " -> " + status);
        }

        notification.setStatus(status);

        return Optional.of(notificationRepository.save(notification));
    }
        public Optional<Notification> archiveNotification(Long id) {
            Optional<Notification> optionalNotification =
                    notificationRepository.findById(id);

            if (optionalNotification.isEmpty()) {
                return Optional.empty();
            }

            Notification notification = optionalNotification.get();
            notification.setArchived(true);

            return Optional.of(notificationRepository.save(notification));
        }
}