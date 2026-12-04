package com.smarthomerentalplatform.model.response;

import java.time.Instant;

public record FavoriteResponse(Long id, PropertySummaryResponse property, Instant createdAt) {
}
