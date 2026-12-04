package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.model.request.PropertySearchRequest;
import com.smarthomerentalplatform.model.response.PropertyDetailResponse;
import com.smarthomerentalplatform.rest.api.PropertyApi;
import com.smarthomerentalplatform.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import com.smarthomerentalplatform.model.request.CreateCommentRequest;
import com.smarthomerentalplatform.model.response.HostReviewResponse;
import com.smarthomerentalplatform.service.ReviewService;

@RestController
@RequiredArgsConstructor
public class PropertyController implements PropertyApi {
    private final PropertyService propertyService;
    private final ReviewService reviewService;

    @Override
    public ResponseEntity<PageResponse<PropertySummaryResponse>> getPublishedProperties(
            PropertySearchRequest request) {
        return ResponseEntity.ok(propertyService.searchPublishedProperties(request));
    }

    @Override
    public ResponseEntity<PropertyDetailResponse> getPublishedPropertyDetails(Long propertyId) {
        return ResponseEntity.ok(propertyService.getPublishedPropertyDetails(propertyId));
    }

    @Override
    public ResponseEntity<HostReviewResponse> commentOnProperty(Long propertyId, CreateCommentRequest request) {
        return ResponseEntity.status(201).body(reviewService.commentOnProperty(propertyId, request));
    }
}
