package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.mapper.UserMapper;
import com.smarthomerentalplatform.model.request.RejectOwnerRequest;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminOwnerServiceImplTest {
    @Mock private UserRepository userRepository;
    @Spy private UserMapper userMapper = new UserMapper();
    @InjectMocks private AdminOwnerServiceImpl service;

    @Test
    void listsPendingOwners() {
        User owner = owner(4L, AccountStatus.PENDING_APPROVAL);
        when(userRepository.findByRoleAndStatus(eq(UserRole.OWNER), eq(AccountStatus.PENDING_APPROVAL), any()))
                .thenReturn(new PageImpl<>(List.of(owner), PageRequest.of(0, 10), 1));

        var response = service.getPendingOwners(0, 10);

        assertEquals(1, response.content().size());
        assertEquals("owner@example.com", response.content().get(0).email());
        assertEquals(1, response.totalElements());
    }

    @Test
    void rejectsInvalidPagination() {
        assertThrows(BadRequestException.class, () -> service.getPendingOwners(-1, 10));
        assertThrows(BadRequestException.class, () -> service.getPendingOwners(0, 0));
        verifyNoInteractions(userRepository);
    }

    @Test
    void returnsOwnerDetailsAndRejectsMissingOrNonOwnerAccounts() {
        when(userRepository.findById(4L)).thenReturn(Optional.of(owner(4L, AccountStatus.ACTIVE)));
        UserResponse response = service.getOwnerDetails(4L);
        assertEquals(4L, response.id());
        assertEquals(UserRole.OWNER, response.role());

        when(userRepository.findById(5L)).thenReturn(Optional.of(user(5L, UserRole.CUSTOMER, AccountStatus.ACTIVE)));
        assertThrows(NotFoundException.class, () -> service.getOwnerDetails(5L));
        assertThrows(BadRequestException.class, () -> service.getOwnerDetails(0L));
    }

    @Test
    void approvesPendingOwnerAndClearsRejectionReason() {
        User owner = owner(4L, AccountStatus.PENDING_APPROVAL);
        owner.setRejectionReason("Old reason");
        when(userRepository.findById(4L)).thenReturn(Optional.of(owner));

        UserResponse response = service.approveOwner(4L);

        assertEquals(AccountStatus.ACTIVE, owner.getStatus());
        assertNull(owner.getRejectionReason());
        assertEquals(AccountStatus.ACTIVE, response.status());
    }

    @Test
    void rejectsPendingOwnerAndValidatesReasonAndState() {
        User owner = owner(4L, AccountStatus.PENDING_APPROVAL);
        when(userRepository.findById(4L)).thenReturn(Optional.of(owner));

        UserResponse response = service.rejectOwner(4L, new RejectOwnerRequest("  Thiếu giấy tờ  "));

        assertEquals(AccountStatus.REJECTED, owner.getStatus());
        assertEquals("Thiếu giấy tờ", owner.getRejectionReason());
        assertEquals(owner.getRejectionReason(), response.rejectionReason());
        assertThrows(BadRequestException.class, () -> service.rejectOwner(4L, new RejectOwnerRequest(" ")));
        assertThrows(BadRequestException.class,
                () -> service.rejectOwner(4L, new RejectOwnerRequest("x".repeat(501))));

        owner.setStatus(AccountStatus.ACTIVE);
        assertThrows(BadRequestException.class,
                () -> service.rejectOwner(4L, new RejectOwnerRequest("Lý do")));
    }

    private User owner(Long id, AccountStatus status) { return user(id, UserRole.OWNER, status); }

    private User user(Long id, UserRole role, AccountStatus status) {
        User user = new User();
        user.setEmail("owner@example.com");
        user.setFullName("Owner");
        user.setRole(role);
        user.setStatus(status);
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        return user;
    }
}
