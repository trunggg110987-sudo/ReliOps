package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.RejectPropertyRequest;
import com.smarthomerentalplatform.model.response.AdminPropertyResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.rest.api.AdminPropertyApi;
import com.smarthomerentalplatform.service.AdminPropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AdminPropertyController implements AdminPropertyApi {
    private final AdminPropertyService adminPropertyService;

    @Override
    public ResponseEntity<PageResponse<AdminPropertyResponse>> getPendingProperties(int page, int size) {
        return ResponseEntity.ok(adminPropertyService.getPendingProperties(page, size));
    }

    @Override
    public ResponseEntity<AdminPropertyResponse> getPropertyDetails(Long propertyId) {
        return ResponseEntity.ok(adminPropertyService.getPropertyDetails(propertyId));
    }

    @Override
    public ResponseEntity<AdminPropertyResponse> approveProperty(Long propertyId) {
        return ResponseEntity.ok(adminPropertyService.approveProperty(propertyId));
    }

    @Override
    public ResponseEntity<AdminPropertyResponse> rejectProperty(Long propertyId, RejectPropertyRequest request) {
        return ResponseEntity.ok(adminPropertyService.rejectProperty(propertyId, request));
    }
}
