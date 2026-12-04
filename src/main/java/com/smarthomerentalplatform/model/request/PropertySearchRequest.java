package com.smarthomerentalplatform.model.request;

import com.smarthomerentalplatform.repository.status.PropertyType;
import com.smarthomerentalplatform.util.AppConstant;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertySearchRequest {
    @Positive
    private Long districtId;

    @Positive
    private Long provinceId;

    private PropertyType propertyType;

    @PositiveOrZero
    @Digits(integer = 13, fraction = 2)
    private BigDecimal minRent;

    @PositiveOrZero
    @Digits(integer = 13, fraction = 2)
    private BigDecimal maxRent;

    @DecimalMin("0.01")
    @Digits(integer = 6, fraction = 2)
    private BigDecimal minArea;

    @PositiveOrZero
    private Integer minBedrooms;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate availableOn;

    private int page = AppConstant.DEFAULT_PAGE_NUMBER;

    private int size = AppConstant.DEFAULT_PAGE_SIZE;

    private String sortBy = "createdAt";

    private String sortDirection = "DESC";
}
