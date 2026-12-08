package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.District;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface DistrictRepository extends JpaRepository<District, Long> {
    List<District> findByProvinceIdAndActiveTrue(Long provinceId);

    @EntityGraph(attributePaths = "province")
    List<District> findByProvinceIdAndActiveTrueOrderByNameAsc(Long provinceId);

    java.util.Optional<District> findByIdAndActiveTrue(Long id);
}
