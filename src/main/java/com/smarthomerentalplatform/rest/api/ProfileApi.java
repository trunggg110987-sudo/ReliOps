package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.ChangePasswordRequest;
import com.smarthomerentalplatform.model.request.ProfileUpdateRequest;
import com.smarthomerentalplatform.model.response.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/profile")
public interface ProfileApi {
    @GetMapping
    ResponseEntity<UserResponse> getProfile();

    @PutMapping
    ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody ProfileUpdateRequest request);

    @PostMapping("/change-password")
    ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request);

    @PostMapping("/request-host")
    ResponseEntity<UserResponse> requestHost();
}
