package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.repository.NotificationRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.Notification;
import com.smarthomerentalplatform.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {
    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;
    @Mock private CurrentUserService currentUserService;
    @InjectMocks private NotificationServiceImpl service;

    @Test
    void listsOnlyCurrentUsersNotifications() {
        Notification notification = new Notification();
        notification.setId(5L);
        notification.setTitle("New booking");
        notification.setMessage("Request received");
        notification.setCreatedAt(Instant.now());
        when(currentUserService.getCurrentUserId()).thenReturn(9L);
        when(userRepository.existsById(9L)).thenReturn(true);
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(eq(9L), any()))
                .thenReturn(new PageImpl<>(List.of(notification), PageRequest.of(0, 10), 1));

        var result = service.getCurrentUserNotifications(0, 10);

        assertEquals(1, result.totalElements());
        assertEquals("New booking", result.content().get(0).title());
        verify(notificationRepository).findByUserIdOrderByCreatedAtDesc(eq(9L), any());
    }

    @Test
    void rejectsInvalidPaginationWithoutQueryingNotifications() {
        assertThrows(BadRequestException.class, () -> service.getCurrentUserNotifications(-1, 10));
        assertThrows(BadRequestException.class, () -> service.getCurrentUserNotifications(0, 101));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void marksOnlyOwnedNotificationAsRead() {
        Notification notification = new Notification();
        notification.setId(5L);
        notification.setTitle("New booking");
        notification.setMessage("Request received");
        notification.setCreatedAt(Instant.now());
        when(currentUserService.getCurrentUserId()).thenReturn(9L);
        when(notificationRepository.findByIdAndUserId(5L, 9L)).thenReturn(Optional.of(notification));

        var response = service.markAsRead(5L);

        assertNotNull(response.readAt());
        assertEquals(notification.getReadAt(), response.readAt());
        assertThrows(BadRequestException.class, () -> service.markAsRead(0L));
    }
}
