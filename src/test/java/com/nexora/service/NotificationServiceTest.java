package com.nexora.service;

import com.nexora.entity.Notification;
import com.nexora.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;
    @Test
    void shouldRejectInvalidStatusTransition() {

        Notification notification = new Notification(
                "alice@example.com",
                "Welcome to Nexora"
        );

        notification.setStatus("PROCESSING");

        when(notificationRepository.findById(2L))
                .thenReturn(Optional.of(notification));

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.updateNotificationStatus(
                        2L, "PENDING"
                )
        );

        verify(notificationRepository, never()).save(any());
    }
    @Test
    void shouldCreateNotificationSuccessfully() {

        Notification notification = new Notification(
                "alice@example.com",
                "Welcome to Nexora"
        );

        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(notification);

        Notification result = notificationService.createNotification(
                "alice@example.com",
                "Welcome to Nexora"
        );

        assertNotNull(result);
        assertEquals("alice@example.com", result.getRecipient());
        assertEquals("PENDING", result.getStatus());

        verify(notificationRepository, times(1))
                .save(any(Notification.class));
    }
    @Test
    void shouldRejectUpdateForArchivedNotification() {

        Notification notification = new Notification(
                "alice@example.com",
                "Welcome to Nexora"
        );

        notification.setArchived(true);

        when(notificationRepository.findById(3L))
                .thenReturn(Optional.of(notification));

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.updateNotificationStatus(
                        3L, "PROCESSING"
                )
        );

        verify(notificationRepository, never()).save(any());
    }
    @Test
    void shouldArchiveNotificationSuccessfully() {

        Notification notification = new Notification(
                "alice@example.com",
                "Welcome to Nexora"
        );

        when(notificationRepository.findById(4L))
                .thenReturn(Optional.of(notification));

        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = notificationService
                .archiveNotification(4L)
                .orElseThrow();

        assertTrue(result.isArchived());

        verify(notificationRepository, times(1))
                .save(notification);
    }
    @Test
    void shouldReturnEmptyWhenNotificationDoesNotExist() {

        when(notificationRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Notification> result =
                notificationService.getNotification(99L);

        assertTrue(result.isEmpty());

        verify(notificationRepository, times(1))
                .findById(99L);
    }
    @Test
    void shouldGetNotificationsWithPagination() {

        Pageable expectedPageable = PageRequest.of(
                0, 10, Sort.by("createdAt").descending()
        );

        Page<Notification> expectedPage =
                new PageImpl<>(List.of(), expectedPageable, 0);

        when(notificationRepository.findByArchivedFalse(any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<Notification> result =
                notificationService.getAllNotifications(0, 10);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());

        verify(notificationRepository).findByArchivedFalse(
                argThat(pageable ->
                        pageable.getPageNumber() == 0
                                && pageable.getPageSize() == 10
                                && pageable.getSort().getOrderFor("createdAt")
                                .getDirection() == Sort.Direction.DESC
                )
        );
    }
}