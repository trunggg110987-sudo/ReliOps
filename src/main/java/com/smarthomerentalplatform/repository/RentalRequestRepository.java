package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.RentalRequest;
import com.smarthomerentalplatform.repository.status.RentalRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {
    @EntityGraph(attributePaths = {"property", "property.owner", "customer"})
    Page<RentalRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);

    @EntityGraph(attributePaths = {"property", "customer"})
    Page<RentalRequest> findByPropertyOwnerIdAndStatusOrderByCreatedAtDesc(
            Long ownerId, RentalRequestStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"property", "customer"})
    Page<RentalRequest> findByPropertyOwnerIdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);

    java.util.Optional<RentalRequest> findByIdAndCustomerId(Long id, Long customerId);

    @EntityGraph(attributePaths = {"property", "customer"})
    java.util.Optional<RentalRequest> findByIdAndPropertyOwnerId(Long id, Long ownerId);

    boolean existsByCustomerIdAndPropertyIdAndStatus(Long customerId, Long propertyId, RentalRequestStatus status);
}
