package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.rest.api.PropertyApi;
import com.smarthomerentalplatform.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PropertyController implements PropertyApi {
    private final PropertyService propertyService;

    @Override
    public ResponseEntity<PageResponse<PropertySummaryResponse>> getPublishedProperties(
            Long districtId, int page, int size) {
        return ResponseEntity.ok(propertyService.getPublishedProperties(districtId, page, size));
    }
}
