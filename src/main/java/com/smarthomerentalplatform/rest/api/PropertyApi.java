package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.model.response.PropertyDetailResponse;
import com.smarthomerentalplatform.model.request.PropertySearchRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import com.smarthomerentalplatform.model.request.CreateCommentRequest;
import com.smarthomerentalplatform.model.response.HostReviewResponse;

@RequestMapping("/api/v1/properties")
public interface PropertyApi {
    @GetMapping
    ResponseEntity<PageResponse<PropertySummaryResponse>> getPublishedProperties(
            @Valid @ModelAttribute PropertySearchRequest request);

    @GetMapping("/{propertyId}")
    ResponseEntity<PropertyDetailResponse> getPublishedPropertyDetails(@PathVariable Long propertyId);

    @PostMapping("/{propertyId}/comments")
    ResponseEntity<HostReviewResponse> commentOnProperty(
            @PathVariable Long propertyId, @Valid @RequestBody CreateCommentRequest request);
}
