package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.model.request.RejectOwnerRequest;

public interface AdminOwnerService {
    PageResponse<UserResponse> getPendingOwners(int page, int size);

    UserResponse getOwnerDetails(Long ownerId);

    UserResponse approveOwner(Long ownerId);

    UserResponse rejectOwner(Long ownerId, RejectOwnerRequest request);
}
