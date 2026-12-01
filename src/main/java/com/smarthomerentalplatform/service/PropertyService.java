package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;

public interface PropertyService {
    PageResponse<PropertySummaryResponse> getPublishedProperties(Long districtId, int page, int size);
}
