package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ForbiddenException;
import com.smarthomerentalplatform.exception.UnauthorizedException;
import com.smarthomerentalplatform.mapper.UserMapper;
import com.smarthomerentalplatform.model.request.ChangePasswordRequest;
import com.smarthomerentalplatform.model.request.ProfileUpdateRequest;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import com.smarthomerentalplatform.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {
    @Mock private UserRepository userRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private PasswordEncoder passwordEncoder;
    @Spy private UserMapper userMapper = new UserMapper();
    @InjectMocks private ProfileServiceImpl service;

    @Test
    void updatesProfileAndReturnsCurrentProfile() {
        User user = user(UserRole.CUSTOMER, AccountStatus.ACTIVE);
        givenUser(user);
        var response = service.updateProfile(new ProfileUpdateRequest(" New Name ", "09876543210"));
        assertEquals("New Name", user.getFullName());
        assertEquals("09876543210", user.getPhone());
        assertEquals("New Name", response.fullName());
        assertEquals("New Name", service.getProfile().fullName());
    }

    @Test
    void rejectsInvalidProfile() {
        assertThrows(BadRequestException.class, () -> service.updateProfile(null));
        assertThrows(BadRequestException.class,
                () -> service.updateProfile(new ProfileUpdateRequest("  ", "123")));
    }

    @Test
    void changesPasswordOnlyAfterMatchingCurrentPassword() {
        User user = user(UserRole.CUSTOMER, AccountStatus.ACTIVE);
        givenUser(user);
        when(passwordEncoder.matches("old-password", "old-hash")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "old-hash")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");

        service.changePassword(new ChangePasswordRequest("old-password", "new-password"));

        assertEquals("new-hash", user.getPassword());
        when(passwordEncoder.matches("wrong-password", "new-hash")).thenReturn(false);
        assertThrows(UnauthorizedException.class,
                () -> service.changePassword(new ChangePasswordRequest("wrong-password", "next-password")));
        assertThrows(BadRequestException.class,
                () -> service.changePassword(new ChangePasswordRequest("old-password", "short")));
    }

    @Test
    void submitsHostRequestAndBlocksAlreadyOwner() {
        User customer = user(UserRole.CUSTOMER, AccountStatus.ACTIVE);
        givenUser(customer);
        var response = service.requestHost();
        assertEquals(UserRole.OWNER, customer.getRole());
        assertEquals(AccountStatus.PENDING_APPROVAL, customer.getStatus());
        assertEquals(AccountStatus.PENDING_APPROVAL, response.status());

        User owner = user(UserRole.OWNER, AccountStatus.ACTIVE);
        givenUser(owner);
        assertThrows(ForbiddenException.class, service::requestHost);
    }

    private void givenUser(User user) {
        when(currentUserService.getCurrentUserId()).thenReturn(6L);
        when(userRepository.findById(6L)).thenReturn(Optional.of(user));
    }

    private User user(UserRole role, AccountStatus status) {
        User user = new User();
        user.setEmail("customer@example.com");
        user.setFullName("Customer");
        user.setPhone("0123456789");
        user.setRole(role);
        user.setStatus(status);
        user.setPassword("old-hash");
        return user;
    }
}
