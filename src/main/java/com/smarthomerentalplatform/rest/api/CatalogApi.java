package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.response.AmenityResponse;
import com.smarthomerentalplatform.model.response.DistrictResponse;
import com.smarthomerentalplatform.model.response.ProvinceResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@RequestMapping("/api/v1/locations")
public interface CatalogApi {
    @GetMapping("/provinces")
    ResponseEntity<List<ProvinceResponse>> getProvinces();

    @GetMapping("/provinces/{provinceId}/districts")
    ResponseEntity<List<DistrictResponse>> getDistricts(@PathVariable Long provinceId);

    @GetMapping("/amenities")
    ResponseEntity<List<AmenityResponse>> getAmenities();
}
