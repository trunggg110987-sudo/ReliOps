package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    boolean existsByCustomerIdAndPropertyId(Long customerId, Long propertyId);
    Optional<Favorite> findByCustomerIdAndPropertyId(Long customerId, Long propertyId);

    @EntityGraph(attributePaths = {"property", "property.district", "property.district.province"})
    Page<Favorite> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);
}
