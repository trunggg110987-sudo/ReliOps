package com.smarthomerentalplatform.mapper;

import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserMapperTest {
    private final UserMapper mapper = new UserMapper();

    @Test
    void mapsRegistrationRequestAndTrimsTextFields() {
        RegisterRequest request = RegisterRequest.builder()
                .email(" owner@example.com ").fullName(" Lan Nguyen ").phone(" 0123456789 ")
                .role(UserRole.OWNER).password("password123").build();

        User user = mapper.toUser(request, "encoded");

        assertEquals("owner@example.com", user.getEmail());
        assertEquals("Lan Nguyen", user.getFullName());
        assertEquals("0123456789", user.getPhone());
        assertEquals("encoded", user.getPassword());
        assertEquals(UserRole.OWNER, user.getRole());
    }

    @Test
    void mapsUserResponseIncludingRejectionReason() {
        User user = new User();
        user.setEmail("owner@example.com");
        user.setFullName("Lan Nguyen");
        user.setPhone("0123456789");
        user.setRole(UserRole.OWNER);
        user.setStatus(AccountStatus.REJECTED);
        user.setRejectionReason("Thiếu thông tin");

        UserResponse response = mapper.toUserResponse(user);

        assertEquals("owner@example.com", response.email());
        assertEquals(UserRole.OWNER, response.role());
        assertEquals(AccountStatus.REJECTED, response.status());
        assertEquals("Thiếu thông tin", response.rejectionReason());
    }
}
