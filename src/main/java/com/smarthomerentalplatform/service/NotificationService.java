package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.response.NotificationResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.entity.User;

public interface NotificationService {
    void create(User user, String title, String message);
    PageResponse<NotificationResponse> getCurrentUserNotifications(int page, int size);
    NotificationResponse markAsRead(Long notificationId);
}
