package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.model.request.RejectPropertyRequest;
import com.smarthomerentalplatform.repository.PropertyAmenityRepository;
import com.smarthomerentalplatform.repository.PropertyImageRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.PropertyType;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminPropertyServiceImplTest {
    @Mock private PropertyRepository propertyRepository;
    @Mock private PropertyImageRepository propertyImageRepository;
    @Mock private PropertyAmenityRepository propertyAmenityRepository;
    @Mock private UserRepository userRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private NotificationService notificationService;
    @InjectMocks private AdminPropertyServiceImpl service;

    @Test
    void approvesPendingPropertyAndNotifiesOwner() {
        Property property = property();
        User admin = new User();
        when(propertyRepository.findByIdAndStatus(11L, PropertyStatus.PENDING_APPROVAL)).thenReturn(Optional.of(property));
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(11L)).thenReturn(List.of());
        when(propertyAmenityRepository.findByPropertyId(11L)).thenReturn(List.of());

        var response = service.approveProperty(11L);

        assertEquals(PropertyStatus.PUBLISHED, response.status());
        assertEquals("Host", response.ownerName());
        assertNotNull(property.getReviewedAt());
        assertSame(admin, property.getReviewedBy());
        verify(notificationService).create(eq(property.getOwner()), eq("Tin nhà đã được duyệt"), anyString());
    }

    @Test
    void rejectsPendingPropertyWithReasonAndNotifiesOwner() {
        Property property = property();
        when(propertyRepository.findByIdAndStatus(11L, PropertyStatus.PENDING_APPROVAL)).thenReturn(Optional.of(property));
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));
        when(propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(11L)).thenReturn(List.of());
        when(propertyAmenityRepository.findByPropertyId(11L)).thenReturn(List.of());

        var response = service.rejectProperty(11L, new RejectPropertyRequest("  Need clearer photos  "));

        assertEquals(PropertyStatus.REJECTED, response.status());
        assertEquals("Need clearer photos", response.rejectionReason());
        verify(notificationService).create(eq(property.getOwner()), eq("Tin nhà cần chỉnh sửa"), contains("Need clearer photos"));
    }

    @Test
    void validatesRejectionRequestAndOnlyProcessesPendingProperties() {
        assertThrows(BadRequestException.class, () -> service.rejectProperty(11L, null));
        assertThrows(BadRequestException.class,
                () -> service.rejectProperty(11L, new RejectPropertyRequest(" ")));
        assertThrows(BadRequestException.class, () -> service.getPendingProperties(-1, 10));
        verifyNoInteractions(propertyRepository);
    }

    private Property property() {
        User owner = new User();
        owner.setFullName("Host");
        owner.setEmail("host@example.com");
        com.smarthomerentalplatform.repository.entity.Province province =
                new com.smarthomerentalplatform.repository.entity.Province();
        province.setName("Hanoi");
        com.smarthomerentalplatform.repository.entity.District district =
                new com.smarthomerentalplatform.repository.entity.District();
        district.setName("District 1");
        district.setProvince(province);
        Property property = new Property();
        property.setOwner(owner);
        property.setDistrict(district);
        property.setId(11L);
        property.setTitle("Test property");
        property.setDescription("Details");
        property.setPropertyType(PropertyType.APARTMENT);
        property.setAddressDetail("12 Main Street");
        property.setArea(new BigDecimal("50.00"));
        property.setMonthlyRent(new BigDecimal("500.00"));
        property.setElectricityPrice(new BigDecimal("0.20"));
        property.setWaterPrice(new BigDecimal("0.10"));
        property.setStatus(PropertyStatus.PENDING_APPROVAL);
        return property;
    }
}
