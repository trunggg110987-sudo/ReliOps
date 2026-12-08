package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.PropertyImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {
    List<PropertyImage> findByPropertyIdOrderBySortOrderAsc(Long propertyId);
    void deleteByPropertyId(Long propertyId);
}
