package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.ForbiddenException;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.UnauthorizedException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.mapper.UserMapper;
import com.smarthomerentalplatform.model.request.ChangePasswordRequest;
import com.smarthomerentalplatform.model.request.ProfileUpdateRequest;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserResponse getProfile() {
        return userMapper.toUserResponse(currentUser());
    }

    @Override
    @Transactional
    public UserResponse updateProfile(ProfileUpdateRequest request) {
        if (request == null || request.getFullName() == null || request.getFullName().isBlank()
                || request.getFullName().length() > 100
                || (request.getPhone() != null && !request.getPhone().matches("^[0-9]{10,11}$"))) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        User user = currentUser();
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone() == null ? null : request.getPhone().trim());
        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        if (request == null || request.getCurrentPassword() == null || request.getNewPassword() == null
                || request.getNewPassword().length() < 8 || request.getNewPassword().length() > 100) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        User user = currentUser();
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_CREDENTIALS));
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    }

    @Override
    @Transactional
    public UserResponse requestHost() {
        User user = currentUser();
        if (user.getRole() != UserRole.CUSTOMER || user.getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException(new ErrorInfo(DomainCode.ACCESS_DENIED));
        }
        user.setRole(UserRole.OWNER);
        user.setStatus(AccountStatus.PENDING_APPROVAL);
        user.setRejectionReason(null);
        return userMapper.toUserResponse(user);
    }

    private User currentUser() {
        return userRepository.findById(currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
    }
}
