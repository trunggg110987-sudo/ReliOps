package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.Contract;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    @EntityGraph(attributePaths = {"property", "property.owner", "customer", "rentalRequest"})
    Optional<Contract> findByRentalRequestId(Long rentalRequestId);

    @EntityGraph(attributePaths = {"property", "property.owner", "customer", "rentalRequest"})
    Optional<Contract> findByRentalRequestIdAndPropertyOwnerId(Long rentalRequestId, Long ownerId);

    @EntityGraph(attributePaths = {"property", "property.owner", "customer", "rentalRequest"})
    Optional<Contract> findByIdAndCustomerId(Long id, Long customerId);

    @EntityGraph(attributePaths = {"property", "property.owner", "customer", "rentalRequest"})
    Optional<Contract> findByRentalRequestIdAndCustomerId(Long rentalRequestId, Long customerId);

    @EntityGraph(attributePaths = {"property", "property.owner", "customer", "rentalRequest"})
    Optional<Contract> findByIdAndPropertyOwnerId(Long id, Long ownerId);

    @EntityGraph(attributePaths = {"property", "property.owner", "customer", "rentalRequest"})
    List<Contract> findByPropertyOwnerIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
            Long ownerId, LocalDate from, LocalDate to);
}
