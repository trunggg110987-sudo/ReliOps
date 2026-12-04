package com.smarthomerentalplatform.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingRequest {
    @NotNull
    @Positive
    private Long propertyId;

    @NotNull
    private LocalDate desiredStartDate;

    @NotNull
    private LocalDate desiredEndDate;

    @Size(max = 2000)
    private String message;
}
