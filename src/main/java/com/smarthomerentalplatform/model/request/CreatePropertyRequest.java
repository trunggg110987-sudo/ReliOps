package com.smarthomerentalplatform.model.request;

import com.smarthomerentalplatform.repository.status.PropertyType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePropertyRequest {

    @NotBlank
    @Size(max = 160)
    private String title;

    @NotBlank
    private String description;

    @NotNull
    private PropertyType propertyType;

    @NotNull
    @Positive
    private Long districtId;

    @NotBlank
    @Size(max = 255)
    private String addressDetail;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 6, fraction = 2)
    private BigDecimal area;

    @PositiveOrZero
    private int bedroomCount;

    @PositiveOrZero
    private int bathroomCount;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal monthlyRent;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    private BigDecimal electricityPrice;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    private BigDecimal waterPrice;

    @Size(max = 20)
    private List<@NotBlank @Size(max = 500) String> imagePaths;

    @Size(max = 30)
    private List<@NotNull @Positive Long> amenityIds;
}
