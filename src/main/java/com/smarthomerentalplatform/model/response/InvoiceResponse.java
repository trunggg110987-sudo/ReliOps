package com.smarthomerentalplatform.model.response;

import com.smarthomerentalplatform.repository.status.InvoiceStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record InvoiceResponse(
        Long id,
        Long contractId,
        Long propertyId,
        String propertyTitle,
        LocalDate billingPeriod,
        BigDecimal rentAmount,
        BigDecimal previousElectricityIndex,
        BigDecimal currentElectricityIndex,
        BigDecimal electricityAmount,
        BigDecimal previousWaterIndex,
        BigDecimal currentWaterIndex,
        BigDecimal waterAmount,
        BigDecimal otherFees,
        BigDecimal totalAmount,
        InvoiceStatus status,
        Instant issuedAt,
        LocalDate dueDate,
        PaymentResponse payment) {
}
