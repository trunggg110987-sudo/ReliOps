package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1")
public interface HomeApi {
    @GetMapping
    ResponseEntity<PageResponse<PropertySummaryResponse>> getHome();
}
