package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.util.AppConstant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/properties")
public interface PropertyApi {
    @GetMapping
    ResponseEntity<PageResponse<PropertySummaryResponse>> getPublishedProperties(
            @RequestParam(required = false) Long districtId,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);
}
