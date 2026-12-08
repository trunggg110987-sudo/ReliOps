package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.LoginRequest;
import com.smarthomerentalplatform.model.request.LogoutRequest;
import com.smarthomerentalplatform.model.request.RefreshTokenRequest;
import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.response.LoginResponse;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.rest.api.AuthApi;
import com.smarthomerentalplatform.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class AuthController implements AuthApi {

    private final AuthService authService;

    @Override
    public ResponseEntity<UserResponse> register(RegisterRequest request) {
        log.info("Register request with FullName : {}", request.getFullName());
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @Override
    public ResponseEntity<LoginResponse> login(LoginRequest request) {
        log.info("Login request with email : {}", request.getEmail());
        return ResponseEntity.ok(authService.login(request));
    }

    @Override
    public ResponseEntity<LoginResponse> refreshToken(RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @Override
    public ResponseEntity<UserResponse> getCurrentUser() {
        return ResponseEntity.ok(authService.getCurrentUser());
    }

    @Override
    public ResponseEntity<Void> logout(String authorizationHeader, LogoutRequest request) {
        authService.logout(authorizationHeader, request);
        return ResponseEntity.noContent().build();
    }
}
