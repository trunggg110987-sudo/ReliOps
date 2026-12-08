package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.request.ChangePasswordRequest;
import com.smarthomerentalplatform.model.request.ProfileUpdateRequest;
import com.smarthomerentalplatform.model.response.UserResponse;

public interface ProfileService {
    UserResponse getProfile();
    UserResponse updateProfile(ProfileUpdateRequest request);
    void changePassword(ChangePasswordRequest request);
    UserResponse requestHost();
}
