package com.playnow.service;

import com.playnow.exception.ResourceNotFoundException;
import com.playnow.model.Notification;
import com.playnow.model.NotificationType;
import com.playnow.model.Role;
import com.playnow.repository.NotificationRepository;
import com.playnow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests of the notifications module.
 */
class NotificationServiceTest {

    private NotificationRepository notificationRepository;
    private UserRepository userRepository;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        userRepository = mock(UserRepository.class);
        service = new NotificationService(notificationRepository, userRepository);
    }

    @Test
    @DisplayName("Marking all as read only changes the user's unread notifications")
    void markAllAsRead() {
        Notification a = new Notification(TestData.user(3, Role.CLIENT), NotificationType.OUTBID, "Message A");
        Notification b = new Notification(TestData.user(3, Role.CLIENT), NotificationType.NEW_BID, "Message B");
        when(userRepository.existsById(3)).thenReturn(true);
        when(notificationRepository.findByUserIdAndReadFalse(3)).thenReturn(List.of(a, b));

        assertEquals(2, service.markAllAsRead(3));
        assertTrue(a.isRead());
        assertTrue(b.isRead());
    }

    @Test
    @DisplayName("Marking a missing notification throws not found (404)")
    void markMissingNotification() {
        when(notificationRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.markAsRead(99, 2));
    }
}
