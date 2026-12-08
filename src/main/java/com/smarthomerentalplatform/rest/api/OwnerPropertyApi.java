package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.CreatePropertyRequest;
import com.smarthomerentalplatform.model.request.PropertyStatusPeriodRequest;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertyOwnerResponse;
import com.smarthomerentalplatform.util.AppConstant;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/owner/properties")
public interface OwnerPropertyApi {

    @GetMapping
    ResponseEntity<PageResponse<PropertyOwnerResponse>> getCurrentOwnerProperties(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{propertyId}")
    ResponseEntity<PropertyOwnerResponse> getCurrentOwnerProperty(@PathVariable Long propertyId);

    @PostMapping
    ResponseEntity<PropertyOwnerResponse> createProperty(@Valid @RequestBody CreatePropertyRequest request);

    @PutMapping("/{propertyId}")
    ResponseEntity<PropertyOwnerResponse> updateProperty(
            @PathVariable Long propertyId, @Valid @RequestBody CreatePropertyRequest request);

    @PostMapping("/{propertyId}/status-period")
    ResponseEntity<PropertyOwnerResponse> updatePropertyStatusPeriod(
            @PathVariable Long propertyId, @Valid @RequestBody PropertyStatusPeriodRequest request);

    @DeleteMapping("/{propertyId}/images/{imageId}")
    ResponseEntity<Void> deletePropertyImage(@PathVariable Long propertyId, @PathVariable Long imageId);

    @DeleteMapping("/{propertyId}")
    ResponseEntity<Void> deleteProperty(@PathVariable Long propertyId);
}
