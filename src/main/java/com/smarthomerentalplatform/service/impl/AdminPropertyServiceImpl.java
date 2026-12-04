package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.request.RejectPropertyRequest;
import com.smarthomerentalplatform.model.response.AdminPropertyResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.PropertyAmenityRepository;
import com.smarthomerentalplatform.repository.PropertyImageRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.AdminPropertyService;
import com.smarthomerentalplatform.service.NotificationService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminPropertyServiceImpl implements AdminPropertyService {
    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final PropertyAmenityRepository propertyAmenityRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    @Override
    public PageResponse<AdminPropertyResponse> getPendingProperties(int page, int size) {
        validatePage(page, size);
        Page<Property> properties = propertyRepository.findByStatus(PropertyStatus.PENDING_APPROVAL,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt")));
        List<AdminPropertyResponse> content = new ArrayList<>();
        for (Property property : properties.getContent()) content.add(toResponse(property));
        return new PageResponse<>(content, properties.getNumber(), properties.getSize(), properties.getTotalElements(),
                properties.getTotalPages(), properties.isLast());
    }

    @Override
    public AdminPropertyResponse getPropertyDetails(Long propertyId) {
        return toResponse(findPendingProperty(propertyId));
    }

    @Override
    @Transactional
    public AdminPropertyResponse approveProperty(Long propertyId) {
        Property property = findPendingProperty(propertyId);
        User admin = userRepository.findById(currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
        property.setStatus(PropertyStatus.PUBLISHED);
        property.setRejectionReason(null);
        property.setReviewedBy(admin);
        property.setReviewedAt(Instant.now());
        notificationService.create(property.getOwner(), "Tin nhà đã được duyệt",
                "Tin đăng " + property.getTitle() + " đã được duyệt và hiển thị công khai.");
        return toResponse(property);
    }

    @Override
    @Transactional
    public AdminPropertyResponse rejectProperty(Long propertyId, RejectPropertyRequest request) {
        if (request == null || !StringUtils.hasText(request.getReason()) || request.getReason().length() > 500) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Property property = findPendingProperty(propertyId);
        User admin = userRepository.findById(currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
        property.setStatus(PropertyStatus.REJECTED);
        property.setRejectionReason(request.getReason().trim());
        property.setReviewedBy(admin);
        property.setReviewedAt(Instant.now());
        notificationService.create(property.getOwner(), "Tin nhà cần chỉnh sửa",
                "Tin đăng " + property.getTitle() + " bị từ chối: " + property.getRejectionReason());
        return toResponse(property);
    }

    private Property findPendingProperty(Long propertyId) {
        if (propertyId == null || propertyId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        return propertyRepository.findByIdAndStatus(propertyId, PropertyStatus.PENDING_APPROVAL)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private AdminPropertyResponse toResponse(Property property) {
        List<String> images = new ArrayList<>();
        propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(property.getId())
                .forEach(image -> images.add(image.getImagePath()));
        List<String> amenities = new ArrayList<>();
        propertyAmenityRepository.findByPropertyId(property.getId()).stream()
                .filter(link -> link.getAmenity().isActive())
                .forEach(link -> amenities.add(link.getAmenity().getName()));
        return new AdminPropertyResponse(property.getId(), property.getTitle(), property.getDescription(),
                property.getPropertyType(), property.getAddressDetail(), property.getDistrict().getName(),
                property.getDistrict().getProvince().getName(), property.getArea(), property.getBedroomCount(),
                property.getBathroomCount(), property.getMonthlyRent(), property.getElectricityPrice(),
                property.getWaterPrice(), property.getOwner().getId(), property.getOwner().getFullName(),
                property.getOwner().getEmail(), property.getStatus(), property.getRejectionReason(),
                List.copyOf(images), List.copyOf(amenities));
    }
}
