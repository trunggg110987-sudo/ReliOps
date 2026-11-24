package com.smarthomerentalplatform.model.response;

import com.smarthomerentalplatform.repository.status.PropertyType;
import java.math.BigDecimal;

public record PropertySummaryResponse(Long id, String title, PropertyType propertyType, String addressDetail,
        String districtName, String provinceName, BigDecimal area, int bedroomCount, int bathroomCount,
        BigDecimal monthlyRent) {
}
