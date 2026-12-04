package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertyOwnerResponse;
import com.smarthomerentalplatform.model.request.CreatePropertyRequest;
import com.smarthomerentalplatform.rest.api.OwnerPropertyApi;
import com.smarthomerentalplatform.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import com.smarthomerentalplatform.model.request.PropertyStatusPeriodRequest;

@RestController
@RequiredArgsConstructor
public class OwnerPropertyController implements OwnerPropertyApi {

    private final PropertyService propertyService;

    @Override
    public ResponseEntity<PageResponse<PropertyOwnerResponse>> getCurrentOwnerProperties(int page, int size) {
        return ResponseEntity.ok(propertyService.getCurrentOwnerProperties(page, size));
    }

    @Override
    public ResponseEntity<PropertyOwnerResponse> getCurrentOwnerProperty(Long propertyId) {
        return ResponseEntity.ok(propertyService.getCurrentOwnerProperty(propertyId));
    }

    @Override
    public ResponseEntity<PropertyOwnerResponse> createProperty(CreatePropertyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.createProperty(request));
    }

    @Override
    public ResponseEntity<PropertyOwnerResponse> updateProperty(Long propertyId, CreatePropertyRequest request) {
        return ResponseEntity.ok(propertyService.updateProperty(propertyId, request));
    }

    @Override
    public ResponseEntity<PropertyOwnerResponse> updatePropertyStatusPeriod(
            Long propertyId, PropertyStatusPeriodRequest request) {
        return ResponseEntity.ok(propertyService.updatePropertyStatusPeriod(propertyId, request));
    }

    @Override
    public ResponseEntity<Void> deletePropertyImage(Long propertyId, Long imageId) {
        propertyService.deletePropertyImage(propertyId, imageId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteProperty(Long propertyId) {
        propertyService.deleteProperty(propertyId);
        return ResponseEntity.noContent().build();
    }
}
