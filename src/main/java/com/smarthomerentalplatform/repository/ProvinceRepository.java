package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.Province;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProvinceRepository extends JpaRepository<Province, Long> {
    java.util.List<Province> findByActiveTrueOrderByNameAsc();
}
