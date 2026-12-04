package com.smarthomerentalplatform.model.response;

import java.time.Instant;

public record PropertyReviewResponse(Long id, String customerName, int rating, String comment, Instant createdAt) {
}
