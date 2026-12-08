package com.smarthomerentalplatform.model.response;

import com.smarthomerentalplatform.repository.status.PropertyType;

import java.math.BigDecimal;
import java.util.List;

public record PropertyDetailResponse(
        Long id,
        String title,
        String description,
        PropertyType propertyType,
        String addressDetail,
        String districtName,
        String provinceName,
        BigDecimal area,
        int bedroomCount,
        int bathroomCount,
        BigDecimal monthlyRent,
        BigDecimal electricityPrice,
        BigDecimal waterPrice,
        List<String> imagePaths,
        List<String> amenities,
        List<PropertyReviewResponse> reviews
) {
}
