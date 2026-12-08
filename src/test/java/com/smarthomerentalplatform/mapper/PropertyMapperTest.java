package com.smarthomerentalplatform.mapper;

import com.smarthomerentalplatform.model.response.PropertyDetailResponse;
import com.smarthomerentalplatform.model.response.PropertyOwnerResponse;
import com.smarthomerentalplatform.model.response.PropertySummaryResponse;
import com.smarthomerentalplatform.repository.entity.District;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.Province;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.PropertyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PropertyMapperTest {
    private final PropertyMapper mapper = new PropertyMapper();
    private Property property;

    @BeforeEach
    void setUp() {
        Province province = new Province();
        province.setName("Hà Nội");
        District district = new District();
        district.setName("Cầu Giấy");
        district.setProvince(province);

        property = new Property();
        property.setId(12L);
        property.setTitle("Căn hộ sáng");
        property.setDescription("Gần công viên");
        property.setPropertyType(PropertyType.APARTMENT);
        property.setAddressDetail("Số 1 đường A");
        property.setDistrict(district);
        property.setArea(new BigDecimal("55.50"));
        property.setBedroomCount(2);
        property.setBathroomCount(1);
        property.setMonthlyRent(new BigDecimal("12000000.00"));
        property.setElectricityPrice(new BigDecimal("3500.00"));
        property.setWaterPrice(new BigDecimal("100000.00"));
        property.setStatus(PropertyStatus.REJECTED);
        property.setRejectionReason("Thiếu giấy tờ");
    }

    @Test
    void mapsOwnerResponseIncludingStatusAndRejectionReason() {
        PropertyOwnerResponse response = mapper.toOwnerResponse(property);

        assertEquals(12L, response.id());
        assertEquals("Căn hộ sáng", response.title());
        assertEquals(PropertyType.APARTMENT, response.propertyType());
        assertEquals("Cầu Giấy", response.districtName());
        assertEquals("Hà Nội", response.provinceName());
        assertEquals(PropertyStatus.REJECTED, response.status());
        assertEquals("Thiếu giấy tờ", response.rejectionReason());
    }

    @Test
    void mapsSummaryResponseWithoutPrivateDetails() {
        PropertySummaryResponse response = mapper.toSummaryResponse(property);

        assertEquals(12L, response.id());
        assertEquals("Số 1 đường A", response.addressDetail());
        assertEquals("Cầu Giấy", response.districtName());
        assertEquals(new BigDecimal("12000000.00"), response.monthlyRent());
    }

    @Test
    void mapsDetailResponseAndCopiesCollections() {
        List<String> images = new ArrayList<>(List.of("a.jpg", "b.jpg"));
        List<String> amenities = new ArrayList<>(List.of("Wifi", "Thang máy"));

        PropertyDetailResponse response = mapper.toDetailResponse(property, images, amenities);
        images.add("later.jpg");
        amenities.clear();

        assertEquals("Gần công viên", response.description());
        assertEquals(new BigDecimal("3500.00"), response.electricityPrice());
        assertEquals(List.of("a.jpg", "b.jpg"), response.imagePaths());
        assertEquals(List.of("Wifi", "Thang máy"), response.amenities());
        assertThrows(UnsupportedOperationException.class, () -> response.imagePaths().add("x.jpg"));
    }
}
