package com.smarthomerentalplatform.model.response;

import java.time.Instant;

public record ChatMessageResponse(
        Long id,
        Long conversationId,
        Long senderId,
        String senderName,
        String content,
        Instant sentAt,
        Instant readAt) {
}
