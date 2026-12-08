package com.smarthomerentalplatform.mapper;

import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.repository.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toUser(RegisterRequest request, String encodedPassword) {
        User user = new User();
        user.setEmail(request.getEmail().trim());
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        user.setRole(request.getRole());
        user.setPassword(encodedPassword);
        return user;
    }

    public UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus())
                .rejectionReason(user.getRejectionReason())
                .build();
    }
}
