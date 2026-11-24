package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.service.PropertyService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {
    private final PropertyRepository propertyRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PropertySummaryResponse> getPublishedProperties(Long districtId, int page, int size) {
        validateSearchCriteria(districtId, page, size);
        Page<Property> properties = findPublishedProperties(districtId, page, size);
        return PageResponse.from(properties.map(this::toSummaryResponse));
    }

    private void validateSearchCriteria(Long districtId, int page, int size) {
        if ((districtId != null && districtId <= 0) || page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private Page<Property> findPublishedProperties(Long districtId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        if (districtId == null) {
            return propertyRepository.findByStatus(PropertyStatus.PUBLISHED, pageable);
        }
        return propertyRepository.findByStatusAndDistrictId(PropertyStatus.PUBLISHED, districtId, pageable);
    }

    private PropertySummaryResponse toSummaryResponse(Property property) {
        return new PropertySummaryResponse(property.getId(), property.getTitle(), property.getPropertyType(),
                property.getAddressDetail(), property.getDistrict().getName(),
                property.getDistrict().getProvince().getName(), property.getArea(), property.getBedroomCount(),
                property.getBathroomCount(), property.getMonthlyRent());
    }
}
