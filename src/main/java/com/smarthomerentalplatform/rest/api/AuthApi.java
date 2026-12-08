package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.model.request.LoginRequest;
import com.smarthomerentalplatform.model.request.LogoutRequest;
import com.smarthomerentalplatform.model.request.RefreshTokenRequest;
import com.smarthomerentalplatform.model.response.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@Validated
@RequestMapping("/api/v1/auth")
public interface AuthApi {

    @PostMapping("/register")
    ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request);

    @PostMapping("/login")
    ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request);

    @PostMapping("/refresh")
    ResponseEntity<LoginResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request);

    @GetMapping("/me")
    ResponseEntity<UserResponse> getCurrentUser();

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorizationHeader,
                                @RequestBody(required = false) LogoutRequest request);
}
