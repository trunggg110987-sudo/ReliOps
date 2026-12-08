package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.model.response.PropertyDetailResponse;
import com.smarthomerentalplatform.model.response.PropertyOwnerResponse;
import com.smarthomerentalplatform.model.request.CreatePropertyRequest;
import com.smarthomerentalplatform.model.request.PropertyStatusPeriodRequest;
import com.smarthomerentalplatform.model.request.PropertySearchRequest;

public interface PropertyService {
    PageResponse<PropertySummaryResponse> getPublishedProperties(Long districtId, int page, int size);

    PageResponse<PropertySummaryResponse> searchPublishedProperties(PropertySearchRequest request);

    PropertyDetailResponse getPublishedPropertyDetails(Long propertyId);

    PageResponse<PropertyOwnerResponse> getCurrentOwnerProperties(int page, int size);

    PropertyOwnerResponse createProperty(CreatePropertyRequest request);

    void deletePropertyImage(Long propertyId, Long imageId);

    PropertyOwnerResponse getCurrentOwnerProperty(Long propertyId);

    PropertyOwnerResponse updateProperty(Long propertyId, CreatePropertyRequest request);

    PropertyOwnerResponse updatePropertyStatusPeriod(Long propertyId, PropertyStatusPeriodRequest request);

    void deleteProperty(Long propertyId);
}
