package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.RejectPropertyRequest;
import com.smarthomerentalplatform.model.response.AdminPropertyResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.util.AppConstant;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/admin/properties")
public interface AdminPropertyApi {
    @GetMapping("/pending")
    ResponseEntity<PageResponse<AdminPropertyResponse>> getPendingProperties(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{propertyId}")
    ResponseEntity<AdminPropertyResponse> getPropertyDetails(@PathVariable Long propertyId);

    @PostMapping("/{propertyId}/approve")
    ResponseEntity<AdminPropertyResponse> approveProperty(@PathVariable Long propertyId);

    @PostMapping("/{propertyId}/reject")
    ResponseEntity<AdminPropertyResponse> rejectProperty(
            @PathVariable Long propertyId, @Valid @RequestBody RejectPropertyRequest request);
}
