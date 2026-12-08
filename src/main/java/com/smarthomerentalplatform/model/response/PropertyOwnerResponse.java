package com.smarthomerentalplatform.model.response;

import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.PropertyType;

import java.math.BigDecimal;

public record PropertyOwnerResponse(
        Long id,
        String title,
        PropertyType propertyType,
        String addressDetail,
        String districtName,
        String provinceName,
        BigDecimal area,
        int bedroomCount,
        int bathroomCount,
        BigDecimal monthlyRent,
        PropertyStatus status,
        String rejectionReason
) {
}
