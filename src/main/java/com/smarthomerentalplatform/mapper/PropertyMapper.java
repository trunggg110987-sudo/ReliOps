package com.smarthomerentalplatform.mapper;

import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.model.response.PropertyDetailResponse;
import com.smarthomerentalplatform.model.response.PropertyOwnerResponse;
import com.smarthomerentalplatform.model.response.PropertyReviewResponse;
import com.smarthomerentalplatform.repository.entity.Property;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PropertyMapper {

    public PropertyOwnerResponse toOwnerResponse(Property property) {
        return new PropertyOwnerResponse(
                property.getId(),
                property.getTitle(),
                property.getPropertyType(),
                property.getAddressDetail(),
                property.getDistrict().getName(),
                property.getDistrict().getProvince().getName(),
                property.getArea(),
                property.getBedroomCount(),
                property.getBathroomCount(),
                property.getMonthlyRent(),
                property.getStatus(),
                property.getRejectionReason());
    }

    public PropertyDetailResponse toDetailResponse(
            Property property, List<String> imagePaths, List<String> amenities) {
        return toDetailResponse(property, imagePaths, amenities, List.of());
    }

    public PropertyDetailResponse toDetailResponse(
            Property property, List<String> imagePaths, List<String> amenities, List<PropertyReviewResponse> reviews) {
        return new PropertyDetailResponse(
                property.getId(),
                property.getTitle(),
                property.getDescription(),
                property.getPropertyType(),
                property.getAddressDetail(),
                property.getDistrict().getName(),
                property.getDistrict().getProvince().getName(),
                property.getArea(),
                property.getBedroomCount(),
                property.getBathroomCount(),
                property.getMonthlyRent(),
                property.getElectricityPrice(),
                property.getWaterPrice(),
                List.copyOf(imagePaths),
                List.copyOf(amenities),
                List.copyOf(reviews));
    }

    public PropertySummaryResponse toSummaryResponse(Property property) {
        return new PropertySummaryResponse(
                property.getId(),
                property.getTitle(),
                property.getPropertyType(),
                property.getAddressDetail(),
                property.getDistrict().getName(),
                property.getDistrict().getProvince().getName(),
                property.getArea(),
                property.getBedroomCount(),
                property.getBathroomCount(),
                property.getMonthlyRent());
    }
}
