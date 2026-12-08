package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.PropertyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    @EntityGraph(attributePaths = {"district", "district.province", "owner"})
    java.util.Optional<Property> findByIdAndStatus(Long id, PropertyStatus status);

    @EntityGraph(attributePaths = {"district", "district.province", "owner"})
    Page<Property> findByStatus(PropertyStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"district", "district.province"})
    Page<Property> findByStatusAndDistrictId(PropertyStatus status, Long districtId, Pageable pageable);

    @EntityGraph(attributePaths = {"district", "district.province"})
    @Query("select p from Property p where p.status = :status "
            + "and (:districtId is null or p.district.id = :districtId) "
            + "and (:provinceId is null or p.district.province.id = :provinceId) "
            + "and (:propertyType is null or p.propertyType = :propertyType) "
            + "and (:minRent is null or p.monthlyRent >= :minRent) "
            + "and (:maxRent is null or p.monthlyRent <= :maxRent) "
            + "and (:minArea is null or p.area >= :minArea) "
            + "and (:minBedrooms is null or p.bedroomCount >= :minBedrooms) "
            + "and (:availableOn is null or p.availableFrom is null or p.availableFrom <= :availableOn) "
            + "and (:availableOn is null or p.availableUntil is null or p.availableUntil >= :availableOn)")
    Page<Property> searchPublishedProperties(
            @Param("status") PropertyStatus status,
            @Param("districtId") Long districtId,
            @Param("provinceId") Long provinceId,
            @Param("propertyType") PropertyType propertyType,
            @Param("minRent") BigDecimal minRent,
            @Param("maxRent") BigDecimal maxRent,
            @Param("minArea") BigDecimal minArea,
            @Param("minBedrooms") Integer minBedrooms,
            @Param("availableOn") LocalDate availableOn,
            Pageable pageable);

    @EntityGraph(attributePaths = {"district", "district.province"})
    Page<Property> findByOwnerId(Long ownerId, Pageable pageable);

    @EntityGraph(attributePaths = {"district", "district.province"})
    java.util.Optional<Property> findByIdAndOwnerId(Long id, Long ownerId);

    Page<Property> findByOwnerIdAndStatus(Long ownerId, PropertyStatus status, Pageable pageable);
}
