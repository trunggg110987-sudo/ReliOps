package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.model.request.CreateInvoiceRequest;
import com.smarthomerentalplatform.model.request.RejectPaymentRequest;
import com.smarthomerentalplatform.model.request.ReportPaymentRequest;
import com.smarthomerentalplatform.repository.ContractRepository;
import com.smarthomerentalplatform.repository.InvoiceRepository;
import com.smarthomerentalplatform.repository.PaymentRepository;
import com.smarthomerentalplatform.repository.entity.Contract;
import com.smarthomerentalplatform.repository.entity.Invoice;
import com.smarthomerentalplatform.repository.entity.Payment;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.RentalRequest;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.ContractStatus;
import com.smarthomerentalplatform.repository.status.InvoiceStatus;
import com.smarthomerentalplatform.repository.status.PaymentStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceImplTest {
    @Mock private ContractRepository contractRepository;
    @Mock private InvoiceRepository invoiceRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private NotificationService notificationService;
    @InjectMocks private BillingServiceImpl service;

    @Test
    void createsInvoiceFromRentMetersAndFees() {
        LocalDate month = LocalDate.now().withDayOfMonth(1);
        Contract contract = contract(month);
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(contractRepository.findByIdAndPropertyOwnerId(30L, 1L)).thenReturn(Optional.of(contract));
        when(invoiceRepository.findByContractIdAndBillingPeriod(30L, month)).thenReturn(Optional.empty());
        when(invoiceRepository.findFirstByContractIdAndBillingPeriodBeforeOrderByBillingPeriodDesc(30L, month))
                .thenReturn(Optional.empty());
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice invoice = invocation.getArgument(0);
            invoice.setId(50L);
            return invoice;
        });
        when(paymentRepository.findByInvoiceId(50L)).thenReturn(Optional.empty());
        CreateInvoiceRequest request = new CreateInvoiceRequest(month, new BigDecimal("100.000"),
                new BigDecimal("10.000"), new BigDecimal("5.00"), LocalDate.now().plusDays(14));

        var response = service.createInvoice(30L, request);

        assertEquals(new BigDecimal("1200.00"), response.rentAmount());
        assertEquals(new BigDecimal("20.00"), response.electricityAmount());
        assertEquals(new BigDecimal("1.00"), response.waterAmount());
        assertEquals(new BigDecimal("1226.00"), response.totalAmount());
        assertEquals(InvoiceStatus.UNPAID, response.status());
    }

    @Test
    void reportsExactInvoicePaymentAndMovesInvoiceToReported() {
        Invoice invoice = invoice();
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        when(invoiceRepository.findByIdAndContractCustomerId(50L, 2L)).thenReturn(Optional.of(invoice));
        when(paymentRepository.findByInvoiceId(50L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(60L);
            return payment;
        });

        var response = service.reportPayment(50L, new ReportPaymentRequest(new BigDecimal("1226.00"), "  Bank transfer "));

        assertEquals(PaymentStatus.REPORTED, response.status());
        assertEquals("Bank transfer", response.note());
        assertEquals(InvoiceStatus.PAYMENT_REPORTED, invoice.getStatus());
        verify(notificationService).create(eq(invoice.getContract().getProperty().getOwner()), anyString(), anyString());
    }

    @Test
    void rejectsIncorrectPaymentAmount() {
        Invoice invoice = invoice();
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        when(invoiceRepository.findByIdAndContractCustomerId(50L, 2L)).thenReturn(Optional.of(invoice));
        assertThrows(BadRequestException.class,
                () -> service.reportPayment(50L, new ReportPaymentRequest(new BigDecimal("1.00"), null)));
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void confirmsAndRejectsReportedPaymentWithInvoiceTransitions() {
        Invoice invoice = invoice();
        Payment payment = new Payment();
        payment.setId(60L);
        payment.setInvoice(invoice);
        payment.setAmount(invoice.getTotalAmount());
        payment.setStatus(PaymentStatus.REPORTED);
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(paymentRepository.findByIdAndInvoiceContractPropertyOwnerId(60L, 1L)).thenReturn(Optional.of(payment));

        assertEquals(PaymentStatus.CONFIRMED, service.confirmPayment(60L).status());
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
        payment.setStatus(PaymentStatus.REPORTED);
        invoice.setStatus(InvoiceStatus.PAYMENT_REPORTED);
        assertEquals(PaymentStatus.REJECTED,
                service.rejectPayment(60L, new RejectPaymentRequest("  Need receipt  ")).status());
        assertEquals("Need receipt", payment.getRejectionReason());
        assertEquals(InvoiceStatus.UNPAID, invoice.getStatus());
    }

    @Test
    void preventsUnrelatedUserFromConfirmingPayment() {
        when(currentUserService.getCurrentUserId()).thenReturn(99L);
        when(paymentRepository.findByIdAndInvoiceContractPropertyOwnerId(60L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.confirmPayment(60L));
        verifyNoInteractions(notificationService);
    }

    @Test
    void rejectsInvalidInvoicePeriodAndMeterRegression() {
        Contract contract = contract(LocalDate.now().withDayOfMonth(1));
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(contractRepository.findByIdAndPropertyOwnerId(30L, 1L)).thenReturn(Optional.of(contract));
        LocalDate month = LocalDate.now().withDayOfMonth(1);
        Invoice previous = new Invoice();
        previous.setCurrentElectricityIndex(new BigDecimal("50.000"));
        previous.setCurrentWaterIndex(new BigDecimal("5.000"));
        when(invoiceRepository.findByContractIdAndBillingPeriod(30L, month)).thenReturn(Optional.empty());
        when(invoiceRepository.findFirstByContractIdAndBillingPeriodBeforeOrderByBillingPeriodDesc(30L, month))
                .thenReturn(Optional.of(previous));
        CreateInvoiceRequest request = new CreateInvoiceRequest(month, new BigDecimal("40.000"),
                new BigDecimal("6.000"), BigDecimal.ZERO, LocalDate.now().plusDays(10));

        assertThrows(BadRequestException.class, () -> service.createInvoice(30L, request));
    }

    private Invoice invoice() {
        Contract contract = contract(LocalDate.now().withDayOfMonth(1));
        Invoice invoice = new Invoice();
        invoice.setId(50L);
        invoice.setContract(contract);
        invoice.setTotalAmount(new BigDecimal("1226.00"));
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setDueDate(LocalDate.now().plusDays(10));
        return invoice;
    }

    private Contract contract(LocalDate monthStart) {
        User owner = user(1L, "Host");
        User customer = user(2L, "Guest");
        Property property = new Property();
        property.setId(10L);
        property.setTitle("Rental home");
        property.setOwner(owner);
        Contract contract = new Contract();
        contract.setId(30L);
        contract.setProperty(property);
        contract.setCustomer(customer);
        contract.setStatus(ContractStatus.ACTIVE);
        contract.setStartDate(monthStart);
        contract.setEndDate(monthStart.withDayOfMonth(monthStart.lengthOfMonth()));
        contract.setMonthlyRent(new BigDecimal("1200.00"));
        contract.setElectricityPrice(new BigDecimal("0.20"));
        contract.setWaterPrice(new BigDecimal("0.10"));
        return contract;
    }

    private User user(Long id, String name) {
        User user = new User();
        user.setFullName(name);
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        return user;
    }
}
