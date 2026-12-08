package com.smarthomerentalplatform.model.response;

import com.smarthomerentalplatform.repository.status.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(Long id, BigDecimal amount, PaymentStatus status, Instant reportedAt,
                              Instant confirmedAt, String rejectionReason, String note) {
}
