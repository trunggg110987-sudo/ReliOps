package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.ChangePasswordRequest;
import com.smarthomerentalplatform.model.request.ProfileUpdateRequest;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.rest.api.ProfileApi;
import com.smarthomerentalplatform.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProfileController implements ProfileApi {
    private final ProfileService profileService;

    @Override
    public ResponseEntity<UserResponse> getProfile() {
        return ResponseEntity.ok(profileService.getProfile());
    }

    @Override
    public ResponseEntity<UserResponse> updateProfile(ProfileUpdateRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(request));
    }

    @Override
    public ResponseEntity<Void> changePassword(ChangePasswordRequest request) {
        profileService.changePassword(request);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<UserResponse> requestHost() {
        return ResponseEntity.ok(profileService.requestHost());
    }
}
