package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.rest.api.HomeApi;
import com.smarthomerentalplatform.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HomeController implements HomeApi {
    private final PropertyService propertyService;

    @Override
    public ResponseEntity<PageResponse<PropertySummaryResponse>> getHome() {
        return ResponseEntity.ok(propertyService.getPublishedProperties(null, 0, 10));
    }
}
