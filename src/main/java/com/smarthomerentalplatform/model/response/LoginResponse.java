package com.smarthomerentalplatform.model.response;

import lombok.Builder;

@Builder
public record LoginResponse(
        String accessToken,
        String tokenType,
        String refreshToken,
        long expiresIn
) {
}