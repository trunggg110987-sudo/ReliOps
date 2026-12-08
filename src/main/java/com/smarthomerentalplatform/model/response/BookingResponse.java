package com.smarthomerentalplatform.model.response;

import com.smarthomerentalplatform.repository.status.RentalRequestStatus;
import java.time.LocalDate;

public record BookingResponse(
        Long id,
        Long propertyId,
        String propertyTitle,
        Long customerId,
        String customerName,
        LocalDate desiredStartDate,
        LocalDate desiredEndDate,
        String message,
        RentalRequestStatus status,
        Long contractId) {
}
