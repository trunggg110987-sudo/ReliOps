package com.smarthomerentalplatform.model.response;

import java.time.Instant;

public record HostReviewResponse(
        Long id,
        Long propertyId,
        String propertyTitle,
        Long customerId,
        String customerName,
        int rating,
        String comment,
        Instant createdAt,
        boolean hidden) {
}
