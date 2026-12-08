package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.response.NotificationResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.util.AppConstant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/notifications")
public interface NotificationApi {
    @GetMapping
    ResponseEntity<PageResponse<NotificationResponse>> getNotifications(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @PostMapping("/{notificationId}/read")
    ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long notificationId);
}
