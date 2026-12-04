package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    @EntityGraph(attributePaths = {"property", "customer"})
    Page<Review> findByPropertyOwnerIdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    List<Review> findByPropertyIdAndHiddenFalseOrderByCreatedAtDesc(Long propertyId);

    Optional<Review> findByContractId(Long contractId);

    @EntityGraph(attributePaths = {"property", "customer"})
    Optional<Review> findByIdAndPropertyOwnerId(Long id, Long ownerId);
}
