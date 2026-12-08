package com.smarthomerentalplatform.model.response;

import java.time.Instant;

public record NotificationResponse(Long id, String title, String message, Instant readAt, Instant createdAt) {
}
