package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.mapper.PropertyMapper;
import com.smarthomerentalplatform.model.request.CreatePropertyRequest;
import com.smarthomerentalplatform.model.request.PropertyStatusPeriodRequest;
import com.smarthomerentalplatform.model.request.PropertySearchRequest;
import com.smarthomerentalplatform.model.response.PropertyDetailResponse;
import com.smarthomerentalplatform.model.response.PropertyOwnerResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.PropertyImageRepository;
import com.smarthomerentalplatform.repository.PropertyAmenityRepository;
import com.smarthomerentalplatform.repository.AmenityRepository;
import com.smarthomerentalplatform.repository.DistrictRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.ReviewRepository;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.PropertyAmenity;
import com.smarthomerentalplatform.repository.entity.PropertyImage;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.entity.District;
import com.smarthomerentalplatform.repository.entity.Amenity;
import com.smarthomerentalplatform.repository.entity.Review;
import com.smarthomerentalplatform.model.response.PropertyReviewResponse;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.PropertyService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {
    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final PropertyAmenityRepository propertyAmenityRepository;
    private final AmenityRepository amenityRepository;
    private final DistrictRepository districtRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final PropertyMapper propertyMapper;
    private final CurrentUserService currentUserService;

    @Override
    public PageResponse<PropertySummaryResponse> getPublishedProperties(Long districtId, int page, int size) {
        PropertySearchRequest request = new PropertySearchRequest();
        request.setDistrictId(districtId);
        request.setPage(page);
        request.setSize(size);
        return searchPublishedProperties(request);
    }

    @Override
    public PageResponse<PropertySummaryResponse> searchPublishedProperties(PropertySearchRequest request) {
        validatePropertySearch(request);
        PageRequest pageable = PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(Sort.Direction.valueOf(request.getSortDirection().toUpperCase()), request.getSortBy()));
        Page<Property> properties = propertyRepository.searchPublishedProperties(
                PropertyStatus.PUBLISHED, request.getDistrictId(), request.getProvinceId(), request.getPropertyType(),
                request.getMinRent(), request.getMaxRent(), request.getMinArea(), request.getMinBedrooms(),
                request.getAvailableOn(), pageable);
        List<PropertySummaryResponse> content = new ArrayList<>();
        for (Property property : properties.getContent()) {
            content.add(propertyMapper.toSummaryResponse(property));
        }
        return new PageResponse<>(content, properties.getNumber(), properties.getSize(),
                properties.getTotalElements(), properties.getTotalPages(), properties.isLast());
    }

    private void validatePropertySearch(PropertySearchRequest request) {
        if (request == null || request.getPage() < 0 || request.getSize() < 1
                || request.getSize() > AppConstant.MAX_PAGE_SIZE
                || (request.getDistrictId() != null && request.getDistrictId() < 1)
                || (request.getProvinceId() != null && request.getProvinceId() < 1)
                || (request.getMinRent() != null && request.getMinRent().signum() < 0)
                || (request.getMaxRent() != null && request.getMaxRent().signum() < 0)
                || (request.getMinRent() != null && request.getMaxRent() != null
                && request.getMinRent().compareTo(request.getMaxRent()) > 0)
                || (request.getMinArea() != null && request.getMinArea().signum() <= 0)
                || (request.getMinBedrooms() != null && request.getMinBedrooms() < 0)
                || request.getSortBy() == null
                || !List.of("createdAt", "monthlyRent", "area", "bedroomCount").contains(request.getSortBy())
                || request.getSortDirection() == null
                || (!request.getSortDirection().equalsIgnoreCase("ASC")
                && !request.getSortDirection().equalsIgnoreCase("DESC"))) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    @Override
    @Transactional
    public PropertyDetailResponse getPublishedPropertyDetails(Long propertyId) {
        if (propertyId == null || propertyId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }

        java.util.Optional<Property> propertyOptional =
                propertyRepository.findByIdAndStatus(propertyId, PropertyStatus.PUBLISHED);
        if (propertyOptional.isEmpty()) {
            throw new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND));
        }
        Property property = propertyOptional.get();

        List<String> imagePaths = new ArrayList<>();
        for (com.smarthomerentalplatform.repository.entity.PropertyImage image : propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(propertyId)) {
            imagePaths.add(image.getImagePath());
        }

        List<String> amenities = new ArrayList<>();
        for (com.smarthomerentalplatform.repository.entity.PropertyAmenity propertyAmenity
                : propertyAmenityRepository.findByPropertyId(propertyId)) {
            if (propertyAmenity.getAmenity().isActive()) {
                amenities.add(propertyAmenity.getAmenity().getName());
            }
        }

        List<PropertyReviewResponse> reviews = new ArrayList<>();
        for (Review review : reviewRepository.findByPropertyIdAndHiddenFalseOrderByCreatedAtDesc(propertyId)) {
            reviews.add(new PropertyReviewResponse(review.getId(), review.getCustomer().getFullName(),
                    review.getRating(), review.getComment(), review.getCreatedAt()));
        }
        return propertyMapper.toDetailResponse(property, imagePaths, amenities, reviews);
    }

    @Override
    public PageResponse<PropertyOwnerResponse> getCurrentOwnerProperties(int page, int size) {
        validateSearchCriteria(null, page, size);
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Property> properties = propertyRepository.findByOwnerId(currentUserService.getCurrentUserId(), pageable);
        List<PropertyOwnerResponse> content = new ArrayList<>();
        for (Property property : properties.getContent()) {
            content.add(propertyMapper.toOwnerResponse(property));
        }
        return new PageResponse<>(content, properties.getNumber(), properties.getSize(),
                properties.getTotalElements(), properties.getTotalPages(), properties.isLast());
    }

    @Override
    @Transactional
    public PropertyOwnerResponse createProperty(CreatePropertyRequest request) {
        validateCreateRequest(request);

        java.util.Optional<District> districtOptional = districtRepository.findByIdAndActiveTrue(request.getDistrictId());
        if (districtOptional.isEmpty()) {
            throw new NotFoundException(new ErrorInfo(DomainCode.DISTRICT_NOT_FOUND));
        }
        java.util.Optional<User> ownerOptional = userRepository.findById(currentUserService.getCurrentUserId());
        if (ownerOptional.isEmpty()) {
            throw new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND));
        }

        List<Amenity> amenities = findRequestedAmenities(request.getAmenityIds());
        Property property = new Property();
        property.setOwner(ownerOptional.get());
        property.setDistrict(districtOptional.get());
        property.setTitle(request.getTitle().trim());
        property.setDescription(request.getDescription().trim());
        property.setPropertyType(request.getPropertyType());
        property.setAddressDetail(request.getAddressDetail().trim());
        property.setArea(request.getArea());
        property.setBedroomCount(request.getBedroomCount());
        property.setBathroomCount(request.getBathroomCount());
        property.setMonthlyRent(request.getMonthlyRent());
        property.setElectricityPrice(request.getElectricityPrice());
        property.setWaterPrice(request.getWaterPrice());
        property.setStatus(PropertyStatus.PENDING_APPROVAL);

        Property savedProperty = propertyRepository.save(property);
        savePropertyImages(savedProperty, request.getImagePaths());
        savePropertyAmenities(savedProperty, amenities);
        return propertyMapper.toOwnerResponse(savedProperty);
    }

    @Override
    @Transactional
    public void deletePropertyImage(Long propertyId, Long imageId) {
        if (propertyId == null || propertyId < 1 || imageId == null || imageId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }

        java.util.Optional<Property> propertyOptional =
                propertyRepository.findByIdAndOwnerId(propertyId, currentUserService.getCurrentUserId());
        if (propertyOptional.isEmpty()) {
            throw new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND));
        }

        java.util.Optional<PropertyImage> imageOptional = propertyImageRepository.findById(imageId);
        if (imageOptional.isEmpty() || !imageOptional.get().getProperty().getId().equals(propertyId)) {
            throw new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_IMAGE_NOT_FOUND));
        }
        propertyImageRepository.delete(imageOptional.get());
    }

    @Override
    public PropertyOwnerResponse getCurrentOwnerProperty(Long propertyId) {
        return propertyMapper.toOwnerResponse(findOwnedProperty(propertyId));
    }

    @Override
    @Transactional
    public PropertyOwnerResponse updateProperty(Long propertyId, CreatePropertyRequest request) {
        validateCreateRequest(request);
        Property property = findOwnedProperty(propertyId);
        if (property.getStatus() == PropertyStatus.RENTED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        District district = districtRepository.findByIdAndActiveTrue(request.getDistrictId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.DISTRICT_NOT_FOUND)));
        List<Amenity> amenities = findRequestedAmenities(request.getAmenityIds());
        property.setDistrict(district);
        property.setTitle(request.getTitle().trim());
        property.setDescription(request.getDescription().trim());
        property.setPropertyType(request.getPropertyType());
        property.setAddressDetail(request.getAddressDetail().trim());
        property.setArea(request.getArea());
        property.setBedroomCount(request.getBedroomCount());
        property.setBathroomCount(request.getBathroomCount());
        property.setMonthlyRent(request.getMonthlyRent());
        property.setElectricityPrice(request.getElectricityPrice());
        property.setWaterPrice(request.getWaterPrice());
        property.setStatus(PropertyStatus.PENDING_APPROVAL);
        property.setRejectionReason(null);
        propertyRepository.save(property);
        propertyImageRepository.deleteByPropertyId(propertyId);
        propertyAmenityRepository.deleteByPropertyId(propertyId);
        savePropertyImages(property, request.getImagePaths());
        savePropertyAmenities(property, amenities);
        return propertyMapper.toOwnerResponse(property);
    }

    @Override
    @Transactional
    public PropertyOwnerResponse updatePropertyStatusPeriod(Long propertyId, PropertyStatusPeriodRequest request) {
        if (request == null || request.getAvailableFrom() == null || request.getAvailableUntil() == null
                || request.getStatus() == null || request.getAvailableFrom().isAfter(request.getAvailableUntil())
                || (request.getStatus() != PropertyStatus.PUBLISHED && request.getStatus() != PropertyStatus.INACTIVE)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Property property = findOwnedProperty(propertyId);
        if (property.getStatus() != PropertyStatus.PUBLISHED && property.getStatus() != PropertyStatus.INACTIVE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        property.setAvailableFrom(request.getAvailableFrom());
        property.setAvailableUntil(request.getAvailableUntil());
        property.setStatus(request.getStatus());
        return propertyMapper.toOwnerResponse(property);
    }

    @Override
    @Transactional
    public void deleteProperty(Long propertyId) {
        Property property = findOwnedProperty(propertyId);
        if (property.getStatus() == PropertyStatus.RENTED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        property.setStatus(PropertyStatus.INACTIVE);
        propertyRepository.save(property);
    }

    private Property findOwnedProperty(Long propertyId) {
        if (propertyId == null || propertyId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        return propertyRepository.findByIdAndOwnerId(propertyId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
    }

    private void validateCreateRequest(CreatePropertyRequest request) {
        if (request == null || request.getTitle() == null || request.getTitle().isBlank()
                || request.getDescription() == null || request.getDescription().isBlank()
                || request.getAddressDetail() == null || request.getAddressDetail().isBlank()
                || request.getDistrictId() == null || request.getDistrictId() < 1
                || request.getPropertyType() == null || request.getArea() == null
                || request.getMonthlyRent() == null || request.getElectricityPrice() == null
                || request.getWaterPrice() == null || request.getBedroomCount() < 0
                || request.getBathroomCount() < 0) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private List<Amenity> findRequestedAmenities(List<Long> amenityIds) {
        if (amenityIds == null || amenityIds.isEmpty()) {
            return new ArrayList<>();
        }
        for (int i = 0; i < amenityIds.size(); i++) {
            if (amenityIds.get(i) == null || amenityIds.get(i) < 1) {
                throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
            }
            for (int j = i + 1; j < amenityIds.size(); j++) {
                if (amenityIds.get(i).equals(amenityIds.get(j))) {
                    throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
                }
            }
        }
        List<Amenity> amenities = amenityRepository.findByIdInAndActiveTrue(amenityIds);
        if (amenities.size() != amenityIds.size()) {
            throw new NotFoundException(new ErrorInfo(DomainCode.AMENITY_NOT_FOUND));
        }
        return amenities;
    }

    private void savePropertyImages(Property property, List<String> imagePaths) {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return;
        }
        List<PropertyImage> images = new ArrayList<>();
        for (int i = 0; i < imagePaths.size(); i++) {
            String imagePath = imagePaths.get(i);
            if (imagePath == null || imagePath.isBlank() || imagePath.length() > 500) {
                throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
            }
            PropertyImage image = new PropertyImage();
            image.setProperty(property);
            image.setImagePath(imagePath.trim());
            image.setSortOrder(i);
            images.add(image);
        }
        propertyImageRepository.saveAll(images);
    }

    private void savePropertyAmenities(Property property, List<Amenity> amenities) {
        if (amenities.isEmpty()) {
            return;
        }
        List<PropertyAmenity> propertyAmenities = new ArrayList<>();
        for (Amenity amenity : amenities) {
            PropertyAmenity propertyAmenity = new PropertyAmenity();
            propertyAmenity.setProperty(property);
            propertyAmenity.setAmenity(amenity);
            propertyAmenities.add(propertyAmenity);
        }
        propertyAmenityRepository.saveAll(propertyAmenities);
    }

    private void validateSearchCriteria(Long districtId, int page, int size) {
        if ((districtId != null && districtId <= 0) || page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

}
