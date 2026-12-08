package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.repository.AmenityRepository;
import com.smarthomerentalplatform.repository.DistrictRepository;
import com.smarthomerentalplatform.repository.ProvinceRepository;
import com.smarthomerentalplatform.repository.entity.Amenity;
import com.smarthomerentalplatform.repository.entity.District;
import com.smarthomerentalplatform.repository.entity.Province;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogServiceImplTest {
    @Mock private ProvinceRepository provinceRepository;
    @Mock private DistrictRepository districtRepository;
    @Mock private AmenityRepository amenityRepository;
    @InjectMocks private CatalogServiceImpl service;

    @Test
    void returnsActiveProvincesDistrictsAndAmenities() {
        Province province = new Province(); province.setId(2L); province.setName("City"); province.setCode("CT");
        District district = new District(); district.setId(3L); district.setName("Center"); district.setCode("C");
        district.setProvince(province);
        Amenity amenity = new Amenity(); amenity.setId(4L); amenity.setName("Wifi");
        when(provinceRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(province));
        when(districtRepository.findByProvinceIdAndActiveTrueOrderByNameAsc(2L)).thenReturn(List.of(district));
        when(amenityRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(amenity));

        assertEquals("City", service.getActiveProvinces().get(0).name());
        assertEquals(2L, service.getActiveDistricts(2L).get(0).provinceId());
        assertEquals("Wifi", service.getActiveAmenities().get(0).name());
    }

    @Test
    void rejectsInvalidProvinceForDistrictLookup() {
        assertThrows(BadRequestException.class, () -> service.getActiveDistricts(null));
        assertThrows(BadRequestException.class, () -> service.getActiveDistricts(0L));
        verifyNoInteractions(districtRepository);
    }
}
