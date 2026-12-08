package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.request.LoginRequest;
import com.smarthomerentalplatform.model.request.LogoutRequest;
import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.request.RefreshTokenRequest;
import com.smarthomerentalplatform.model.response.LoginResponse;
import com.smarthomerentalplatform.model.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(RefreshTokenRequest request);

    UserResponse getCurrentUser();

    void logout(String authorizationHeader);

    void logout(String authorizationHeader, LogoutRequest request);
}
