package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.mapper.PropertyMapper;
import com.smarthomerentalplatform.model.request.CreatePropertyRequest;
import com.smarthomerentalplatform.model.request.PropertySearchRequest;
import com.smarthomerentalplatform.model.request.PropertyStatusPeriodRequest;
import com.smarthomerentalplatform.repository.AmenityRepository;
import com.smarthomerentalplatform.repository.DistrictRepository;
import com.smarthomerentalplatform.repository.PropertyAmenityRepository;
import com.smarthomerentalplatform.repository.PropertyImageRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.ReviewRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.*;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.PropertyType;
import com.smarthomerentalplatform.repository.status.UserRole;
import com.smarthomerentalplatform.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertyServiceImplTest {
    @Mock private PropertyRepository propertyRepository;
    @Mock private ReviewRepository reviewRepository;
    @Mock private PropertyImageRepository propertyImageRepository;
    @Mock private PropertyAmenityRepository propertyAmenityRepository;
    @Mock private AmenityRepository amenityRepository;
    @Mock private DistrictRepository districtRepository;
    @Mock private UserRepository userRepository;
    @Mock private CurrentUserService currentUserService;
    @Spy private PropertyMapper propertyMapper = new PropertyMapper();
    @InjectMocks private PropertyServiceImpl service;

    @Test
    void searchesPublishedPropertiesAndMapsPage() {
        Property property = property();
        when(propertyRepository.searchPublishedProperties(eq(PropertyStatus.PUBLISHED), eq(9L),
                isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any()))
                .thenReturn(new PageImpl<>(List.of(property), PageRequest.of(0, 10), 1));

        var response = service.getPublishedProperties(9L, 0, 10);

        assertEquals(1, response.totalElements());
        assertEquals("Cầu Giấy", response.content().get(0).districtName());
        assertEquals("Hà Nội", response.content().get(0).provinceName());
        verify(propertyRepository).searchPublishedProperties(eq(PropertyStatus.PUBLISHED), eq(9L),
                isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any());
    }

    @Test
    void searchesAllDistrictsWhenNoDistrictFilterIsProvided() {
        when(propertyRepository.searchPublishedProperties(eq(PropertyStatus.PUBLISHED), isNull(), isNull(), isNull(),
                isNull(), isNull(), isNull(), isNull(), isNull(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        assertTrue(service.getPublishedProperties(null, 0, 10).content().isEmpty());
        verify(propertyRepository).searchPublishedProperties(eq(PropertyStatus.PUBLISHED), isNull(), isNull(), isNull(),
                isNull(), isNull(), isNull(), isNull(), isNull(), any());
    }

    @Test
    void rejectsInvalidSearchAndPaginationParameters() {
        assertThrows(BadRequestException.class, () -> service.getPublishedProperties(0L, 0, 10));
        assertThrows(BadRequestException.class, () -> service.getPublishedProperties(null, -1, 10));
        assertThrows(BadRequestException.class, () -> service.getPublishedProperties(null, 0, 0));
        assertThrows(BadRequestException.class, () -> service.getPublishedProperties(null, 0, 101));
        verifyNoInteractions(propertyRepository);
    }

    @Test
    void filtersPublishedPropertiesAndAppliesWhitelistedSort() {
        PropertySearchRequest request = new PropertySearchRequest();
        request.setProvinceId(2L);
        request.setPropertyType(PropertyType.APARTMENT);
        request.setMinRent(new BigDecimal("500.00"));
        request.setMaxRent(new BigDecimal("1500.00"));
        request.setMinArea(new BigDecimal("40.00"));
        request.setMinBedrooms(2);
        request.setAvailableOn(java.time.LocalDate.now().plusDays(10));
        request.setSortBy("monthlyRent");
        request.setSortDirection("ASC");
        when(propertyRepository.searchPublishedProperties(eq(PropertyStatus.PUBLISHED), isNull(), eq(2L),
                eq(PropertyType.APARTMENT), eq(new BigDecimal("500.00")), eq(new BigDecimal("1500.00")),
                eq(new BigDecimal("40.00")), eq(2), eq(request.getAvailableOn()), any()))
                .thenReturn(new PageImpl<>(List.of()));

        assertTrue(service.searchPublishedProperties(request).content().isEmpty());
        verify(propertyRepository).searchPublishedProperties(eq(PropertyStatus.PUBLISHED), isNull(), eq(2L),
                eq(PropertyType.APARTMENT), eq(new BigDecimal("500.00")), eq(new BigDecimal("1500.00")),
                eq(new BigDecimal("40.00")), eq(2), eq(request.getAvailableOn()), argThat(pageable ->
                        pageable.getSort().getOrderFor("monthlyRent").isAscending()));
    }

    @Test
    void rejectsInconsistentPriceRangeAndUnapprovedSortFields() {
        PropertySearchRequest request = new PropertySearchRequest();
        request.setMinRent(new BigDecimal("2000.00"));
        request.setMaxRent(new BigDecimal("1000.00"));
        assertThrows(BadRequestException.class, () -> service.searchPublishedProperties(request));
        request.setMinRent(null);
        request.setMaxRent(null);
        request.setSortBy("owner.password");
        assertThrows(BadRequestException.class, () -> service.searchPublishedProperties(request));
        verifyNoInteractions(propertyRepository);
    }

    @Test
    void listsCurrentOwnersPropertiesWithValidatedPagination() {
        when(currentUserService.getCurrentUserId()).thenReturn(3L);
        when(propertyRepository.findByOwnerId(eq(3L), any()))
                .thenReturn(new PageImpl<>(List.of(property()), PageRequest.of(0, 10), 1));

        var response = service.getCurrentOwnerProperties(0, 10);

        assertEquals(1, response.totalElements());
        assertEquals(8L, response.content().get(0).id());
        assertEquals(PropertyStatus.PUBLISHED, response.content().get(0).status());
        assertThrows(BadRequestException.class, () -> service.getCurrentOwnerProperties(-1, 10));
    }

    @Test
    void returnsPublishedPropertyDetailsWithImagesAndActiveAmenities() {
        Property property = property();
        when(propertyRepository.findByIdAndStatus(8L, PropertyStatus.PUBLISHED)).thenReturn(Optional.of(property));
        PropertyImage image = new PropertyImage();
        image.setImagePath("room.jpg");
        when(propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(8L)).thenReturn(List.of(image));
        Amenity active = new Amenity();
        active.setName("Wifi");
        active.setActive(true);
        Amenity inactive = new Amenity();
        inactive.setName("Sauna");
        inactive.setActive(false);
        PropertyAmenity activeLink = new PropertyAmenity();
        activeLink.setAmenity(active);
        PropertyAmenity inactiveLink = new PropertyAmenity();
        inactiveLink.setAmenity(inactive);
        when(propertyAmenityRepository.findByPropertyId(8L)).thenReturn(List.of(activeLink, inactiveLink));
        when(reviewRepository.findByPropertyIdAndHiddenFalseOrderByCreatedAtDesc(8L)).thenReturn(List.of());

        var response = service.getPublishedPropertyDetails(8L);

        assertEquals(List.of("room.jpg"), response.imagePaths());
        assertEquals(List.of("Wifi"), response.amenities());
    }

    @Test
    void returnsNotFoundForUnknownOrUnpublishedPropertyDetails() {
        when(propertyRepository.findByIdAndStatus(8L, PropertyStatus.PUBLISHED)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getPublishedPropertyDetails(8L));
        assertThrows(BadRequestException.class, () -> service.getPublishedPropertyDetails(0L));
        verifyNoInteractions(propertyImageRepository, propertyAmenityRepository);
    }

    @Test
    void createsPendingPropertyWithImagesAndAmenities() {
        when(currentUserService.getCurrentUserId()).thenReturn(3L);
        District district = new District();
        district.setName("Cầu Giấy");
        Province province = new Province();
        province.setName("Hà Nội");
        district.setProvince(province);
        when(districtRepository.findByIdAndActiveTrue(9L)).thenReturn(Optional.of(district));
        User owner = new User();
        owner.setRole(UserRole.OWNER);
        when(userRepository.findById(3L)).thenReturn(Optional.of(owner));
        Amenity amenity = new Amenity();
        amenity.setName("Wifi");
        when(amenityRepository.findByIdInAndActiveTrue(List.of(2L))).thenReturn(List.of(amenity));
        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.createProperty(validRequest());

        assertEquals(PropertyStatus.PENDING_APPROVAL, response.status());
        verify(propertyImageRepository).saveAll(argThat(images -> {
            List<PropertyImage> savedImages = toList(images);
            return savedImages.size() == 1 && savedImages.get(0).getImagePath().equals("room.jpg")
                    && savedImages.get(0).getSortOrder() == 0;
        }));
        verify(propertyAmenityRepository).saveAll(argThat(links -> {
            List<PropertyAmenity> savedLinks = toList(links);
            return savedLinks.size() == 1 && savedLinks.get(0).getAmenity() == amenity;
        }));
    }

    @Test
    void createPropertyValidatesRequestAndReferencedRecords() {
        assertThrows(BadRequestException.class, () -> service.createProperty(null));
        CreatePropertyRequest invalid = validRequest();
        invalid.setTitle(" ");
        assertThrows(BadRequestException.class, () -> service.createProperty(invalid));
        CreatePropertyRequest request = validRequest();
        when(districtRepository.findByIdAndActiveTrue(9L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.createProperty(request));
        verifyNoInteractions(propertyRepository);
    }

    @Test
    void deletesImageOnlyWhenPropertyAndImageBelongToCurrentOwner() {
        when(currentUserService.getCurrentUserId()).thenReturn(3L);
        Property property = property();
        when(propertyRepository.findByIdAndOwnerId(8L, 3L)).thenReturn(Optional.of(property));
        PropertyImage image = new PropertyImage();
        image.setProperty(property);
        when(propertyImageRepository.findById(11L)).thenReturn(Optional.of(image));

        service.deletePropertyImage(8L, 11L);

        verify(propertyImageRepository).delete(image);
        assertThrows(BadRequestException.class, () -> service.deletePropertyImage(0L, 11L));
        PropertyImage imageForDifferentProperty = new PropertyImage();
        Property otherProperty = property();
        otherProperty.setId(99L);
        imageForDifferentProperty.setProperty(otherProperty);
        when(propertyImageRepository.findById(12L)).thenReturn(Optional.of(imageForDifferentProperty));
        assertThrows(NotFoundException.class, () -> service.deletePropertyImage(8L, 12L));
        when(propertyRepository.findByIdAndOwnerId(8L, 3L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.deletePropertyImage(8L, 11L));
    }

    @Test
    void updatesOwnerPropertyAndResetsItsApprovalStatus() {
        Property property = property();
        property.setStatus(PropertyStatus.REJECTED);
        property.setRejectionReason("Fix this");
        when(currentUserService.getCurrentUserId()).thenReturn(3L);
        when(propertyRepository.findByIdAndOwnerId(8L, 3L)).thenReturn(Optional.of(property));
        District district = property.getDistrict();
        when(districtRepository.findByIdAndActiveTrue(9L)).thenReturn(Optional.of(district));

        CreatePropertyRequest request = validRequest();
        request.setAmenityIds(List.of());
        var response = service.updateProperty(8L, request);

        assertEquals(PropertyStatus.PENDING_APPROVAL, response.status());
        assertNull(property.getRejectionReason());
        assertEquals("Căn hộ", property.getTitle());
        verify(propertyImageRepository).deleteByPropertyId(8L);
        verify(propertyAmenityRepository).deleteByPropertyId(8L);
    }

    @Test
    void updatesAvailabilityPeriodAndSoftDeletesProperty() {
        Property property = property();
        when(currentUserService.getCurrentUserId()).thenReturn(3L);
        when(propertyRepository.findByIdAndOwnerId(8L, 3L)).thenReturn(Optional.of(property));
        var response = service.updatePropertyStatusPeriod(8L, new PropertyStatusPeriodRequest(
                java.time.LocalDate.now(), java.time.LocalDate.now().plusMonths(2), PropertyStatus.INACTIVE));
        assertEquals(PropertyStatus.INACTIVE, response.status());
        assertThrows(BadRequestException.class, () -> service.updatePropertyStatusPeriod(8L,
                new PropertyStatusPeriodRequest(java.time.LocalDate.now().plusDays(2), java.time.LocalDate.now(),
                        PropertyStatus.PUBLISHED)));

        property.setStatus(PropertyStatus.PUBLISHED);
        service.deleteProperty(8L);
        assertEquals(PropertyStatus.INACTIVE, property.getStatus());
        verify(propertyRepository).save(property);
    }

    private Property property() {
        Province province = new Province(); province.setName("Hà Nội");
        District district = new District(); district.setName("Cầu Giấy"); district.setProvince(province);
        Property property = new Property();
        property.setId(8L); property.setTitle("Căn hộ"); property.setDescription("Mô tả");
        property.setPropertyType(PropertyType.APARTMENT); property.setAddressDetail("Số 1");
        property.setDistrict(district); property.setArea(new BigDecimal("50.00"));
        property.setBedroomCount(2); property.setBathroomCount(1);
        property.setMonthlyRent(new BigDecimal("10000000.00"));
        property.setElectricityPrice(new BigDecimal("3000.00"));
        property.setWaterPrice(new BigDecimal("100000.00")); property.setStatus(PropertyStatus.PUBLISHED);
        return property;
    }

    private CreatePropertyRequest validRequest() {
        return new CreatePropertyRequest(" Căn hộ ", " Mô tả ", PropertyType.APARTMENT, 9L,
                " Địa chỉ ", new BigDecimal("50.00"), 2, 1,
                new BigDecimal("10000000.00"), new BigDecimal("3000.00"),
                new BigDecimal("100000.00"), List.of(" room.jpg "), List.of(2L));
    }

    private <T> List<T> toList(Iterable<T> values) {
        java.util.ArrayList<T> result = new java.util.ArrayList<>();
        values.forEach(result::add);
        return result;
    }
}
