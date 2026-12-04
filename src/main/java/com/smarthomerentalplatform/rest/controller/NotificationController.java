package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.NotificationResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.rest.api.NotificationApi;
import com.smarthomerentalplatform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class NotificationController implements NotificationApi {
    private final NotificationService notificationService;

    @Override
    public ResponseEntity<PageResponse<NotificationResponse>> getNotifications(int page, int size) {
        return ResponseEntity.ok(notificationService.getCurrentUserNotifications(page, size));
    }

    @Override
    public ResponseEntity<NotificationResponse> markAsRead(Long notificationId) {
        return ResponseEntity.ok(notificationService.markAsRead(notificationId));
    }
}
