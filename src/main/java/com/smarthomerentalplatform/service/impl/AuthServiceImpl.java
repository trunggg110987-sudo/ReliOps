package com.smarthomerentalplatform.service.impl;

import ch.qos.logback.core.util.StringUtil;
import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.ForbiddenException;
import com.smarthomerentalplatform.exception.UnauthorizedException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.mapper.UserMapper;
import com.smarthomerentalplatform.configuration.properties.JwtProperties;
import com.smarthomerentalplatform.model.request.LoginRequest;
import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.request.RefreshTokenRequest;
import com.smarthomerentalplatform.model.response.LoginResponse;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.RevokedTokenRepository;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.entity.RevokedToken;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import com.smarthomerentalplatform.security.JwtTokenProvider;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.AuthService;
import com.smarthomerentalplatform.util.AppConstant;
import com.smarthomerentalplatform.util.TokenHashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final CurrentUserService currentUserService;
    private final UserMapper userMapper;
    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtDecoder jwtDecoder;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        log.info("Start to register user");

        validateRegistrationRequest(request);
        validateRegistrationRole(request.getRole());
        checkEmailExists(request.getEmail());

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = userMapper.toUser(request, encodedPassword);
        user.setStatus(AccountStatus.PENDING_APPROVAL);
        User savedUser = userRepository.save(user);

        log.info("Register user successfully, userId={}", savedUser.getId());

        return userMapper.toUserResponse(savedUser);
    }

    private void validateRegistrationRequest(RegisterRequest request) {
        if (request == null
                || StringUtil.isNullOrEmpty(request.getEmail())
                || StringUtil.isNullOrEmpty(request.getPassword())
                || StringUtil.isNullOrEmpty(request.getFullName())
                || StringUtil.isNullOrEmpty(request.getPhone())
                || request.getRole() == null) {

            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }
    }

    private void validateRegistrationRole(UserRole role) {
        if (role == UserRole.ADMIN) {
            throw new ForbiddenException(new ErrorInfo(DomainCode.ACCESS_DENIED));
        }
    }

    private void checkEmailExists(String email) {
        if (userRepository.existsByEmail(email.trim())) {
            throw new BadRequestException(new ErrorInfo(DomainCode.EMAIL_ALREADY_EXISTS));
        }
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        validateLoginRequest(request);

        User user = findUserByEmail(request.getEmail());
        validatePassword(request.getPassword(), user.getPassword());
        validateAccountStatus(user);

        return createLoginResponse(user);
    }

    private void validateLoginRequest(LoginRequest request) {
        if (request == null
                || StringUtil.isNullOrEmpty(request.getEmail())
                || StringUtil.isNullOrEmpty(request.getPassword())) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }
    }

    private User findUserByEmail(String email) {
        java.util.Optional<User> userOptional = userRepository.findByEmail(email.trim());
        if (userOptional.isEmpty()) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }
        return userOptional.get();
    }

    private void validatePassword(String rawPassword, String encodedPassword) {
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }
    }

    private void validateAccountStatus(User user) {
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException(new ErrorInfo(DomainCode.ACCOUNT_NOT_ACTIVE));
        }
    }

    private LoginResponse createLoginResponse(User user) {
        return new LoginResponse(
                jwtTokenProvider.generateAccessToken(user.getId()),
                jwtTokenProvider.generateRefreshToken(user.getId()),
                AppConstant.BEARER_TOKEN_TYPE,
                jwtProperties.expiration() / 1000,
                jwtProperties.refreshExpiration() / 1000);
    }

    @Override
    @Transactional
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        if (request == null || StringUtil.isNullOrEmpty(request.getRefreshToken())) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
        }

        final var decodedToken = decodeRefreshToken(request.getRefreshToken());
        final Long userId;
        try {
            userId = Long.valueOf(decodedToken.getSubject());
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
        validateAccountStatus(user);
        revokeToken(request.getRefreshToken(), decodedToken.getExpiresAt());
        return createLoginResponse(user);
    }

    private org.springframework.security.oauth2.jwt.Jwt decodeRefreshToken(String refreshToken) {
        try {
            var decodedToken = jwtDecoder.decode(refreshToken);
            if (revokedTokenRepository.existsById(TokenHashUtil.sha256(refreshToken))) {
                throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
            }
            if (decodedToken.getExpiresAt() == null
                    || !decodedToken.getExpiresAt().isAfter(java.time.Instant.now())
                    || !AppConstant.REFRESH.equals(decodedToken.getClaimAsString(AppConstant.TYPE))) {
                throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
            }
            return decodedToken;
        } catch (JwtException exception) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
        }
    }

    @Override
    public UserResponse getCurrentUser() {
        Long userId = currentUserService.getCurrentUserId();
        java.util.Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.USER_NOT_FOUND));
        }
        User user = userOptional.get();
        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.UNAUTHORIZED));
        }
        String token = authorizationHeader.substring(7).trim();
        final org.springframework.security.oauth2.jwt.Jwt decoded;
        try {
            decoded = jwtDecoder.decode(token);
        } catch (JwtException exception) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
        }
        if (!AppConstant.ACCESS.equals(decoded.getClaimAsString(AppConstant.TYPE))) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
        }
        var expiration = decoded.getExpiresAt();
        if (expiration == null || !expiration.isAfter(java.time.Instant.now())) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
        }
        revokeToken(token, expiration);
    }

    private void revokeToken(String token, java.time.Instant expiration) {
        RevokedToken revokedToken = new RevokedToken();
        revokedToken.setTokenHash(TokenHashUtil.sha256(token));
        revokedToken.setExpiresAt(expiration);
        revokedTokenRepository.save(revokedToken);
    }
}
