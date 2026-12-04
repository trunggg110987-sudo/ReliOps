package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.mapper.UserMapper;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.model.request.RejectOwnerRequest;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.AccountStatus;
import com.smarthomerentalplatform.repository.status.UserRole;
import com.smarthomerentalplatform.service.AdminOwnerService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminOwnerServiceImpl implements AdminOwnerService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public PageResponse<UserResponse> getPendingOwners(int page, int size) {
        log.info("Start retrieving pending owners, page={}, size={}", page, size);
        validatePagination(page, size);
        Page<User> owners = findPendingOwners(page, size);
        List<UserResponse> content = new ArrayList<>();
        for (User owner : owners.getContent()) {
            content.add(userMapper.toUserResponse(owner));
        }
        PageResponse<UserResponse> response = new PageResponse<>(content, owners.getNumber(), owners.getSize(),
                owners.getTotalElements(), owners.getTotalPages(), owners.isLast());
        log.info("Retrieved pending owners, count={}, totalElements={}, page={}, size={}",
                response.content().size(), response.totalElements(), response.page(), response.size());
        return response;
    }

    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            log.warn("Invalid pending-owner pagination parameters, page={}, size={}", page, size);
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private Page<User> findPendingOwners(int page, int size) {
        log.debug("Querying owners with status PENDING_APPROVAL, page={}, size={}", page, size);
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
        return userRepository.findByRoleAndStatus(UserRole.OWNER, AccountStatus.PENDING_APPROVAL, pageable);
    }

    @Override
    public UserResponse getOwnerDetails(Long ownerId) {
        log.info("Start retrieving owner details, ownerId={}", ownerId);
        validateOwnerId(ownerId);
        User owner = findOwnerById(ownerId);
        UserResponse response = userMapper.toUserResponse(owner);
        log.info("Retrieved owner details, ownerId={}, status={}", ownerId, owner.getStatus());
        return response;
    }

    private void validateOwnerId(Long ownerId) {
        if (ownerId == null || ownerId < 1) {
            log.warn("Invalid owner ID requested, ownerId={}", ownerId);
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private User findOwnerById(Long ownerId) {
        log.debug("Looking up owner account, ownerId={}", ownerId);
        java.util.Optional<User> ownerOptional = userRepository.findById(ownerId);
        if (ownerOptional.isEmpty() || ownerOptional.get().getRole() != UserRole.OWNER) {
            log.info("Owner account not found, ownerId={}", ownerId);
            throw new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND));
        }
        return ownerOptional.get();
    }

    @Override
    @Transactional
    public UserResponse approveOwner(Long ownerId) {
        User owner = findPendingOwner(ownerId);
        owner.setStatus(AccountStatus.ACTIVE);
        owner.setRejectionReason(null);
        return userMapper.toUserResponse(owner);
    }

    @Override
    @Transactional
    public UserResponse rejectOwner(Long ownerId, RejectOwnerRequest request) {
        validateRejectionRequest(request);
        User owner = findPendingOwner(ownerId);
        owner.setStatus(AccountStatus.REJECTED);
        owner.setRejectionReason(request.getReason().trim());
        return userMapper.toUserResponse(owner);
    }

    private User findPendingOwner(Long ownerId) {
        validateOwnerId(ownerId);
        User owner = findOwnerById(ownerId);
        if (owner.getStatus() != AccountStatus.PENDING_APPROVAL) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        return owner;
    }

    private void validateRejectionRequest(RejectOwnerRequest request) {
        if (request == null || !StringUtils.hasText(request.getReason()) || request.getReason().length() > 500) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }
}
