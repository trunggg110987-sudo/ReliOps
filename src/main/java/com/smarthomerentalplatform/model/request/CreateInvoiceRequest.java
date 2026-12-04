package com.smarthomerentalplatform.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateInvoiceRequest {
    @NotNull
    private LocalDate billingPeriod;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 9, fraction = 3)
    private BigDecimal currentElectricityIndex;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 9, fraction = 3)
    private BigDecimal currentWaterIndex;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal otherFees;

    @NotNull
    private LocalDate dueDate;
}
