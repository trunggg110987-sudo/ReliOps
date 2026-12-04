package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.request.RejectPropertyRequest;
import com.smarthomerentalplatform.model.response.AdminPropertyResponse;
import com.smarthomerentalplatform.model.response.PageResponse;

public interface AdminPropertyService {
    PageResponse<AdminPropertyResponse> getPendingProperties(int page, int size);
    AdminPropertyResponse getPropertyDetails(Long propertyId);
    AdminPropertyResponse approveProperty(Long propertyId);
    AdminPropertyResponse rejectProperty(Long propertyId, RejectPropertyRequest request);
}
