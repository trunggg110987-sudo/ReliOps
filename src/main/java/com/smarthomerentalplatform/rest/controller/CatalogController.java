package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.AmenityResponse;
import com.smarthomerentalplatform.model.response.DistrictResponse;
import com.smarthomerentalplatform.model.response.ProvinceResponse;
import com.smarthomerentalplatform.rest.api.CatalogApi;
import com.smarthomerentalplatform.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CatalogController implements CatalogApi {
    private final CatalogService catalogService;

    @Override
    public ResponseEntity<List<ProvinceResponse>> getProvinces() {
        return ResponseEntity.ok(catalogService.getActiveProvinces());
    }

    @Override
    public ResponseEntity<List<DistrictResponse>> getDistricts(Long provinceId) {
        return ResponseEntity.ok(catalogService.getActiveDistricts(provinceId));
    }

    @Override
    public ResponseEntity<List<AmenityResponse>> getAmenities() {
        return ResponseEntity.ok(catalogService.getActiveAmenities());
    }
}
