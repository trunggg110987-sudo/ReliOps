package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.configuration.properties.JwtProperties;
import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ForbiddenException;
import com.smarthomerentalplatform.exception.UnauthorizedException;
import com.smarthomerentalplatform.mapper.UserMapper;
import com.smarthomerentalplatform.model.request.LoginRequest;
import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.request.RefreshTokenRequest;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.RevokedTokenRepository;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private CurrentUserService currentUserService;
    @Mock private JwtProperties jwtProperties;
    @Mock private RevokedTokenRepository revokedTokenRepository;
    @Mock private JwtDecoder jwtDecoder;
    @Spy private UserMapper userMapper = new UserMapper();
    @InjectMocks private AuthServiceImpl service;

    @Test
    void registersUserAsPendingAndHashesPassword() {
        RegisterRequest request = RegisterRequest.builder().email(" user@example.com ").password("password123")
                .fullName(" User ").phone(" 0123456789 ").role(UserRole.CUSTOMER).build();
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.register(request);

        assertEquals("user@example.com", response.email());
        assertEquals(AccountStatus.PENDING_APPROVAL, response.status());
        verify(userRepository).save(argThat(user -> "encoded".equals(user.getPassword())
                && user.getRole() == UserRole.CUSTOMER));
    }

    @Test
    void registrationRejectsInvalidRequestsAdminAndDuplicateEmail() {
        assertThrows(BadRequestException.class, () -> service.register(null));
        RegisterRequest admin = RegisterRequest.builder().email("admin@example.com").password("password123")
                .fullName("Admin").phone("0123456789").role(UserRole.ADMIN).build();
        assertThrows(ForbiddenException.class, () -> service.register(admin));

        RegisterRequest duplicate = RegisterRequest.builder().email("duplicate@example.com").password("password123")
                .fullName("User").phone("0123456789").role(UserRole.CUSTOMER).build();
        when(userRepository.existsByEmail("duplicate@example.com")).thenReturn(true);
        assertThrows(BadRequestException.class, () -> service.register(duplicate));
        verify(userRepository, never()).save(any());
    }

    @Test
    void logsInActiveUserAndReturnsBearerToken() {
        User user = user(AccountStatus.ACTIVE);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(6L)).thenReturn("jwt-token");
        when(jwtTokenProvider.generateRefreshToken(6L)).thenReturn("refresh-token");
        when(jwtProperties.expiration()).thenReturn(900_000L);

        var response = service.login(new LoginRequest(" user@example.com ", "password123"));

        assertEquals("jwt-token", response.accessToken());
        assertEquals("refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresIn());
    }

    @Test
    void refreshesTokenForValidRefreshTokenAndActiveUser() {
        java.time.Instant now = java.time.Instant.now();
        Jwt decoded = Jwt.withTokenValue("refresh-token").header("alg", "HS256").subject("6")
                .issuedAt(now.minusSeconds(10)).expiresAt(now.plusSeconds(300))
                .claim("type", "refresh").build();
        when(jwtDecoder.decode("refresh-token")).thenReturn(decoded);
        when(revokedTokenRepository.existsById(anyString())).thenReturn(false);
        when(userRepository.findById(6L)).thenReturn(Optional.of(user(AccountStatus.ACTIVE)));
        when(jwtTokenProvider.generateAccessToken(6L)).thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken(6L)).thenReturn("new-refresh-token");
        when(jwtProperties.expiration()).thenReturn(900_000L);

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");
        var response = service.refreshToken(request);

        assertEquals("new-access-token", response.accessToken());
        assertEquals("new-refresh-token", response.refreshToken());
    }

    @Test
    void loginRejectsMissingUserBadPasswordAndInactiveAccount() {
        assertThrows(UnauthorizedException.class, () -> service.login(null));
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequest("missing@example.com", "password123")));

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user(AccountStatus.ACTIVE)));
        when(passwordEncoder.matches("badpass123", "encoded")).thenReturn(false);
        assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequest("user@example.com", "badpass123")));

        when(passwordEncoder.matches("password123", "encoded")).thenReturn(true);
        when(userRepository.findByEmail("pending@example.com")).thenReturn(Optional.of(user(AccountStatus.PENDING_APPROVAL)));
        assertThrows(ForbiddenException.class,
                () -> service.login(new LoginRequest("pending@example.com", "password123")));
    }

    @Test
    void getsCurrentUserAndRejectsUnknownAuthenticatedId() {
        when(currentUserService.getCurrentUserId()).thenReturn(6L);
        when(userRepository.findById(6L)).thenReturn(Optional.of(user(AccountStatus.ACTIVE)));
        assertEquals("user@example.com", service.getCurrentUser().email());

        when(userRepository.findById(6L)).thenReturn(Optional.empty());
        assertThrows(UnauthorizedException.class, service::getCurrentUser);
    }

    @Test
    void logoutRevokesProvidedBearerToken() {
        java.time.Instant now = java.time.Instant.now();
        Jwt decoded = Jwt.withTokenValue("signed-token").header("alg", "HS256").subject("6")
                .issuedAt(now.minusSeconds(10)).expiresAt(now.plusSeconds(300))
                .claim("type", "access").build();
        when(jwtDecoder.decode("signed-token")).thenReturn(decoded);

        service.logout("Bearer signed-token");

        verify(revokedTokenRepository).save(argThat(token -> token.getTokenHash().length() == 64
                && token.getExpiresAt().equals(decoded.getExpiresAt())));
        assertThrows(UnauthorizedException.class, () -> service.logout(null));
    }

    private User user(AccountStatus status) {
        User user = new User();
        user.setEmail("user@example.com"); user.setFullName("User"); user.setPhone("0123456789");
        user.setPassword("encoded"); user.setRole(UserRole.CUSTOMER); user.setStatus(status);
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, 6L);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        return user;
    }
}
