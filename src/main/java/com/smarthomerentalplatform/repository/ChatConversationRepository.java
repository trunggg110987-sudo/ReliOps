package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.ChatConversation;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {
    @EntityGraph(attributePaths = {"property", "owner", "customer"})
    Optional<ChatConversation> findByPropertyIdAndCustomerId(Long propertyId, Long customerId);

    @EntityGraph(attributePaths = {"property", "owner", "customer"})
    Page<ChatConversation> findByCustomerIdOrOwnerIdOrderByLastMessageAtDesc(
            Long customerId, Long ownerId, Pageable pageable);

    @EntityGraph(attributePaths = {"property", "owner", "customer"})
    @NullMarked
    Optional<ChatConversation> findById(Long id);
}
