package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.response.AmenityResponse;
import com.smarthomerentalplatform.model.response.DistrictResponse;
import com.smarthomerentalplatform.model.response.ProvinceResponse;
import java.util.List;

public interface CatalogService {
    List<ProvinceResponse> getActiveProvinces();
    List<DistrictResponse> getActiveDistricts(Long provinceId);
    List<AmenityResponse> getActiveAmenities();
}
