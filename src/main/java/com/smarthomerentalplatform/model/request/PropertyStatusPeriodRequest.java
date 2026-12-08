package com.smarthomerentalplatform.model.request;

import com.smarthomerentalplatform.repository.status.PropertyStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertyStatusPeriodRequest {
    @NotNull
    private LocalDate availableFrom;

    @NotNull
    private LocalDate availableUntil;

    @NotNull
    private PropertyStatus status;
}
