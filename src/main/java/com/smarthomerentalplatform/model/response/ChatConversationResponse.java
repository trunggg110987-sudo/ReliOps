package com.smarthomerentalplatform.model.response;

import java.time.Instant;

public record ChatConversationResponse(
        Long id,
        Long propertyId,
        String propertyTitle,
        Long ownerId,
        String ownerName,
        Long customerId,
        String customerName,
        Instant createdAt,
        Instant lastMessageAt) {
}
