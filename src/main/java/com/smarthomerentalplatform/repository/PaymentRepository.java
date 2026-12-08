package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.Payment;
import com.smarthomerentalplatform.repository.status.PaymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    @EntityGraph(attributePaths = {"invoice", "invoice.contract", "invoice.contract.property", "invoice.contract.customer"})
    Optional<Payment> findByInvoiceId(Long invoiceId);

    @EntityGraph(attributePaths = {"invoice", "invoice.contract", "invoice.contract.property", "invoice.contract.customer",
            "invoice.contract.property.owner"})
    Optional<Payment> findByIdAndInvoiceContractPropertyOwnerId(Long id, Long ownerId);

    @EntityGraph(attributePaths = {"invoice", "invoice.contract", "invoice.contract.property"})
    java.util.List<Payment> findByInvoiceContractPropertyOwnerIdAndStatusAndInvoiceBillingPeriodBetween(
            Long ownerId, PaymentStatus status, java.time.LocalDate from, java.time.LocalDate to);
}
