package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByContractIdAndBillingPeriod(Long contractId, LocalDate billingPeriod);

    Optional<Invoice> findFirstByContractIdAndBillingPeriodBeforeOrderByBillingPeriodDesc(
            Long contractId, LocalDate billingPeriod);

    @EntityGraph(attributePaths = {"contract", "contract.property", "contract.customer"})
    Optional<Invoice> findByIdAndContractCustomerId(Long id, Long customerId);

    @EntityGraph(attributePaths = {"contract", "contract.property", "contract.customer", "contract.property.owner"})
    Optional<Invoice> findByIdAndContractPropertyOwnerId(Long id, Long ownerId);

    @EntityGraph(attributePaths = {"contract", "contract.property", "contract.customer"})
    Page<Invoice> findByContractCustomerIdOrderByBillingPeriodDesc(Long customerId, Pageable pageable);

    @EntityGraph(attributePaths = {"contract", "contract.property", "contract.customer"})
    Page<Invoice> findByContractPropertyOwnerIdOrderByBillingPeriodDesc(Long ownerId, Pageable pageable);
}
