package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.response.AmenityResponse;
import com.smarthomerentalplatform.model.response.DistrictResponse;
import com.smarthomerentalplatform.model.response.ProvinceResponse;
import com.smarthomerentalplatform.repository.AmenityRepository;
import com.smarthomerentalplatform.repository.DistrictRepository;
import com.smarthomerentalplatform.repository.ProvinceRepository;
import com.smarthomerentalplatform.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {
    private final ProvinceRepository provinceRepository;
    private final DistrictRepository districtRepository;
    private final AmenityRepository amenityRepository;

    @Override
    public List<ProvinceResponse> getActiveProvinces() {
        List<ProvinceResponse> result = new ArrayList<>();
        provinceRepository.findByActiveTrueOrderByNameAsc().forEach(
                province -> result.add(new ProvinceResponse(province.getId(), province.getName(), province.getCode())));
        return result;
    }

    @Override
    public List<DistrictResponse> getActiveDistricts(Long provinceId) {
        if (provinceId == null || provinceId < 1) throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        List<DistrictResponse> result = new ArrayList<>();
        districtRepository.findByProvinceIdAndActiveTrueOrderByNameAsc(provinceId).forEach(
                district -> result.add(new DistrictResponse(district.getId(), district.getName(), district.getCode(),
                        district.getProvince().getId())));
        return result;
    }

    @Override
    public List<AmenityResponse> getActiveAmenities() {
        List<AmenityResponse> result = new ArrayList<>();
        amenityRepository.findByActiveTrueOrderByNameAsc().forEach(
                amenity -> result.add(new AmenityResponse(amenity.getId(), amenity.getName())));
        return result;
    }
}
