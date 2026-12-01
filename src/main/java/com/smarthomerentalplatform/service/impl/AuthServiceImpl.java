package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.configuration.properties.JwtProperties;
import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ConflictException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.ForbiddenException;
import com.smarthomerentalplatform.exception.UnauthorizedException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.request.LoginRequest;
import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.response.LoginResponse;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import com.smarthomerentalplatform.security.CustomUserDetails;
import com.smarthomerentalplatform.security.JwtTokenProvider;
import com.smarthomerentalplatform.service.AuthService;
import com.smarthomerentalplatform.util.AppConstant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        log.info("Start to register user");

        validateRegistrationRequest(request);
        validateRegistrationRole(request.getRole());

        String normalizedEmail = request.getEmail().trim().toLowerCase();

        checkEmailExists(normalizedEmail);

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = createUser(request, normalizedEmail, encodedPassword);
        User savedUser = userRepository.save(user);

        log.info("Register user successfully, userId={}", savedUser.getId());

        return UserResponse.builder()
                .id(savedUser.getId())
                .email(savedUser.getEmail())
                .fullName(savedUser.getFullName())
                .phone(savedUser.getPhone())
                .role(savedUser.getRole())
                .status(savedUser.getStatus())
                .build();
    }

    private void validateRegistrationRequest(RegisterRequest request) {
        if (request == null
                || !StringUtils.hasText(request.getEmail())
                || !StringUtils.hasText(request.getPassword())
                || !StringUtils.hasText(request.getFullName())
                || !StringUtils.hasText(request.getPhone())
                || request.getRole() == null) {

            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REGISTRATION_DATA));
        }
    }

    private void validateRegistrationRole(UserRole role) {
        if (role == UserRole.ADMIN) {
            throw new ForbiddenException(new ErrorInfo(DomainCode.ACCESS_DENIED));
        }
    }

    private void checkEmailExists(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(new ErrorInfo(DomainCode.EMAIL_ALREADY_EXISTS));
        }
    }

    private User createUser(RegisterRequest request, String encodedPassword, String normalizedEmail) {
        User user = new User();

        user.setEmail(normalizedEmail);
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        user.setRole(request.getRole());
        user.setPassword(encodedPassword);

        if (request.getRole() == UserRole.CUSTOMER) {
            user.setStatus(AccountStatus.ACTIVE);
        } else if(request.getRole() == UserRole.OWNER) {
            user.setStatus(AccountStatus.PENDING_APPROVAL);
        }

        return user;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Start user login");

        validateLoginRequest(request);

        String normalizedEmail = normalizeEmail(request.getEmail());

        Authentication authentication = authenticate(normalizedEmail, request.getPassword());

        CustomUserDetails userDetails = getUserDetails(authentication);
        Long userId = userDetails.getId();

        String accessToken = generateAccessToken(userId);
        String refreshToken = generateRefreshToken(userId);

        log.info("User login successful, userId=[{}]", userId);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(AppConstant.TOKEN_TYPE)
                .expiresIn(jwtProperties.expiration())
                .build();
    }

    private void validateLoginRequest(LoginRequest request) {
        if (ObjectUtils.isEmpty(request)
                || !StringUtils.hasText(request.getEmail())
                || !StringUtils.hasText(request.getPassword())) {

            log.warn("Login rejected due to invalid request");
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Authentication authenticate(String email, String password) {
        log.debug("Authenticating user");

        try {
            return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        } catch (AuthenticationException ex) {
            log.warn("Authentication failed, exceptionType=[{}]", ex.getClass().getSimpleName());
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }
    }

    private CustomUserDetails getUserDetails(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {
            log.error("Unexpected authentication principal type: [{}]", principal == null ? "null" : principal.getClass().getName());
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }

        return userDetails;
    }

    private String generateAccessToken(Long userId) {
        log.debug("Generating access token, userId=[{}]", userId);
        return jwtTokenProvider.generateAccessToken(userId);
    }

    private String generateRefreshToken(Long userId) {
        log.debug("Generating refresh token, userId=[{}]", userId);
        return jwtTokenProvider.generateRefreshToken(userId);
    }
}
