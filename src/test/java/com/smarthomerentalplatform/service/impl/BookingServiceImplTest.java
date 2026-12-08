package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.model.request.CreateBookingRequest;
import com.smarthomerentalplatform.repository.ContractRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.RentalRequestRepository;
import com.smarthomerentalplatform.repository.PaymentRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.Contract;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.RentalRequest;
import com.smarthomerentalplatform.repository.entity.Invoice;
import com.smarthomerentalplatform.repository.entity.Payment;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.ContractStatus;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.RentalRequestStatus;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {
    @Mock private RentalRequestRepository rentalRequestRepository;
    @Mock private PropertyRepository propertyRepository;
    @Mock private UserRepository userRepository;
    @Mock private ContractRepository contractRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private NotificationService notificationService;
    @InjectMocks private BookingServiceImpl service;

    @Test
    void createsPendingBookingAndNotifiesOwner() {
        User owner = user(1L, "Host");
        User customer = user(2L, "Guest");
        Property property = property(owner);
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        when(propertyRepository.findByIdAndStatus(10L, PropertyStatus.PUBLISHED)).thenReturn(Optional.of(property));
        when(rentalRequestRepository.existsByCustomerIdAndPropertyIdAndStatus(2L, 10L, RentalRequestStatus.PENDING))
                .thenReturn(false);
        when(userRepository.findById(2L)).thenReturn(Optional.of(customer));
        when(rentalRequestRepository.save(any(RentalRequest.class))).thenAnswer(invocation -> {
            RentalRequest saved = invocation.getArgument(0);
            saved.setId(20L);
            return saved;
        });
        CreateBookingRequest request = new CreateBookingRequest(10L, LocalDate.now().plusDays(2),
                LocalDate.now().plusMonths(2), "Interested");

        var response = service.createBooking(request);

        assertEquals(20L, response.id());
        assertEquals(RentalRequestStatus.PENDING, response.status());
        assertEquals(2L, response.customerId());
        verify(notificationService).create(eq(owner), eq("Yêu cầu thuê mới"), contains("Guest"));
    }

    @Test
    void rejectsInvalidOrUnavailableBookingRequests() {
        assertThrows(BadRequestException.class, () -> service.createBooking(null));
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        Property property = property(user(1L, "Host"));
        when(propertyRepository.findByIdAndStatus(10L, PropertyStatus.PUBLISHED)).thenReturn(Optional.of(property));
        CreateBookingRequest invalidPeriod = new CreateBookingRequest(10L, LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2), null);
        assertThrows(BadRequestException.class, () -> service.createBooking(invalidPeriod));

        CreateBookingRequest selfBooking = new CreateBookingRequest(10L, LocalDate.now().plusDays(2),
                LocalDate.now().plusMonths(1), null);
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        assertThrows(BadRequestException.class, () -> service.createBooking(selfBooking));
    }

    @Test
    void approvesRequestCreatesContractAndMovesPropertyToRented() {
        RentalRequest request = booking();
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(rentalRequestRepository.findByIdAndPropertyOwnerId(20L, 1L)).thenReturn(Optional.of(request));
        when(contractRepository.save(any(Contract.class))).thenAnswer(invocation -> {
            Contract saved = invocation.getArgument(0);
            saved.setId(30L);
            return saved;
        });

        var response = service.approveBooking(20L);

        assertEquals(RentalRequestStatus.APPROVED, request.getStatus());
        assertEquals(PropertyStatus.RENTED, request.getProperty().getStatus());
        assertEquals(30L, response.contractId());
        verify(contractRepository).save(argThat(contract -> contract.getMonthlyRent().equals(new BigDecimal("1200.00"))
                && contract.getStatus() == ContractStatus.ACTIVE));
        verify(notificationService).create(eq(request.getCustomer()), eq("Yêu cầu thuê được duyệt"), anyString());
    }

    @Test
    void preventsNonOwnerFromApprovingOrCheckingInAnotherOwnersBooking() {
        when(currentUserService.getCurrentUserId()).thenReturn(99L);
        when(rentalRequestRepository.findByIdAndPropertyOwnerId(20L, 99L)).thenReturn(Optional.empty());
        when(contractRepository.findByRentalRequestIdAndPropertyOwnerId(20L, 99L)).thenReturn(Optional.empty());
        when(contractRepository.findByIdAndPropertyOwnerId(20L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.approveBooking(20L));
        assertThrows(NotFoundException.class, () -> service.checkin(20L));
        verifyNoInteractions(notificationService);
        verify(contractRepository, never()).save(any());
    }

    @Test
    void preventsUnrelatedUserFromCancellingBooking() {
        when(currentUserService.getCurrentUserId()).thenReturn(99L);
        when(rentalRequestRepository.findByIdAndCustomerId(20L, 99L)).thenReturn(Optional.empty());
        when(rentalRequestRepository.findByIdAndPropertyOwnerId(20L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.cancelBooking(20L));
        verifyNoInteractions(contractRepository, notificationService);
    }

    @Test
    void checkinAndCheckoutUpdateContractAndProperty() {
        RentalRequest request = booking();
        request.setId(20L);
        Contract contract = new Contract();
        contract.setId(30L);
        contract.setRentalRequest(request);
        contract.setProperty(request.getProperty());
        contract.setCustomer(request.getCustomer());
        contract.setStatus(ContractStatus.ACTIVE);
        contract.setStartDate(LocalDate.now().minusDays(1));
        contract.setEndDate(LocalDate.now().plusDays(20));
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(contractRepository.findByRentalRequestIdAndPropertyOwnerId(20L, 1L)).thenReturn(Optional.of(contract));

        service.checkin(20L);
        assertNotNull(contract.getCheckedInAt());
        service.checkout(20L);

        assertEquals(ContractStatus.ENDED, contract.getStatus());
        assertNotNull(contract.getCheckedOutAt());
        assertEquals(PropertyStatus.PUBLISHED, request.getProperty().getStatus());
        verify(notificationService, times(2)).create(eq(request.getCustomer()), anyString(), anyString());
    }

    @Test
    void calculatesMonthlyIncomeFromConfirmedPayments() {
        Invoice invoice = new Invoice();
        invoice.setBillingPeriod(LocalDate.of(2026, 2, 1));
        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(new BigDecimal("2800.00"));
        payment.setStatus(PaymentStatus.CONFIRMED);
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(paymentRepository.findByInvoiceContractPropertyOwnerIdAndStatusAndInvoiceBillingPeriodBetween(
                eq(1L), eq(PaymentStatus.CONFIRMED), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(payment));

        var response = service.getIncomeStatistics(2026);

        assertEquals(12, response.size());
        assertEquals(new BigDecimal("2800.00"), response.get(1).income());
        assertEquals(new BigDecimal("0.00"), response.get(0).income());
    }

    private RentalRequest booking() {
        Property property = property(user(1L, "Host"));
        property.setStatus(PropertyStatus.PUBLISHED);
        RentalRequest booking = new RentalRequest();
        booking.setId(20L);
        booking.setProperty(property);
        booking.setCustomer(user(2L, "Guest"));
        booking.setDesiredStartDate(LocalDate.now().plusDays(2));
        booking.setDesiredEndDate(LocalDate.now().plusMonths(1));
        booking.setStatus(RentalRequestStatus.PENDING);
        return booking;
    }

    private Property property(User owner) {
        Property property = new Property();
        property.setId(10L);
        property.setOwner(owner);
        property.setTitle("Apartment");
        property.setMonthlyRent(new BigDecimal("1200.00"));
        property.setElectricityPrice(new BigDecimal("0.20"));
        property.setWaterPrice(new BigDecimal("0.10"));
        property.setStatus(PropertyStatus.PUBLISHED);
        return property;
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
