package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.ForbiddenException;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.request.CreateBookingRequest;
import com.smarthomerentalplatform.model.response.BookingResponse;
import com.smarthomerentalplatform.model.response.IncomeMonthResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.ContractRepository;
import com.smarthomerentalplatform.repository.PaymentRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.RentalRequestRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.Contract;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.RentalRequest;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.ContractStatus;
import com.smarthomerentalplatform.repository.status.PaymentStatus;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.RentalRequestStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.BookingService;
import com.smarthomerentalplatform.service.NotificationService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final RentalRequestRepository rentalRequestRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final ContractRepository contractRepository;
    private final PaymentRepository paymentRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        if (request == null || request.getPropertyId() == null || request.getPropertyId() < 1
                || request.getDesiredStartDate() == null || request.getDesiredEndDate() == null
                || request.getDesiredStartDate().isBefore(LocalDate.now())
                || !request.getDesiredEndDate().isAfter(request.getDesiredStartDate())
                || (request.getMessage() != null && request.getMessage().length() > 2000)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Long customerId = currentUserService.getCurrentUserId();
        Property property = propertyRepository.findByIdAndStatus(request.getPropertyId(), PropertyStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
        if (property.getOwner().getId().equals(customerId)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        if ((property.getAvailableFrom() != null && request.getDesiredStartDate().isBefore(property.getAvailableFrom()))
                || (property.getAvailableUntil() != null
                && request.getDesiredEndDate().isAfter(property.getAvailableUntil()))) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        if (rentalRequestRepository.existsByCustomerIdAndPropertyIdAndStatus(
                customerId, property.getId(), RentalRequestStatus.PENDING)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
        RentalRequest rentalRequest = new RentalRequest();
        rentalRequest.setProperty(property);
        rentalRequest.setCustomer(customer);
        rentalRequest.setDesiredStartDate(request.getDesiredStartDate());
        rentalRequest.setDesiredEndDate(request.getDesiredEndDate());
        rentalRequest.setMessage(request.getMessage() == null ? null : request.getMessage().trim());
        rentalRequest.setStatus(RentalRequestStatus.PENDING);
        RentalRequest saved = rentalRequestRepository.save(rentalRequest);
        notificationService.create(property.getOwner(), "Yêu cầu thuê mới",
                customer.getFullName() + " đã gửi yêu cầu thuê " + property.getTitle());
        return toResponse(saved, null);
    }

    @Override
    public PageResponse<BookingResponse> getMyBookings(int page, int size) {
        validatePage(page, size);
        Page<RentalRequest> bookings = rentalRequestRepository.findByCustomerIdOrderByCreatedAtDesc(
                currentUserService.getCurrentUserId(), pageRequest(page, size));
        return toPage(bookings);
    }

    @Override
    public PageResponse<BookingResponse> getHostRequests(int page, int size) {
        validatePage(page, size);
        Page<RentalRequest> bookings = rentalRequestRepository.findByPropertyOwnerIdAndStatusOrderByCreatedAtDesc(
                currentUserService.getCurrentUserId(), RentalRequestStatus.PENDING, pageRequest(page, size));
        return toPage(bookings);
    }

    @Override
    public PageResponse<BookingResponse> getHostBookings(RentalRequestStatus status, int page, int size) {
        validatePage(page, size);
        Page<RentalRequest> bookings = status == null
                ? rentalRequestRepository.findByPropertyOwnerIdOrderByCreatedAtDesc(
                        currentUserService.getCurrentUserId(), pageRequest(page, size))
                : rentalRequestRepository.findByPropertyOwnerIdAndStatusOrderByCreatedAtDesc(
                        currentUserService.getCurrentUserId(), status, pageRequest(page, size));
        return toPage(bookings);
    }

    @Override
    @Transactional
    public BookingResponse approveBooking(Long bookingId) {
        RentalRequest request = findHostRequest(bookingId);
        if (request.getStatus() != RentalRequestStatus.PENDING
                || request.getProperty().getStatus() != PropertyStatus.PUBLISHED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        request.setStatus(RentalRequestStatus.APPROVED);
        request.setProcessedAt(Instant.now());
        Contract contract = new Contract();
        contract.setProperty(request.getProperty());
        contract.setCustomer(request.getCustomer());
        contract.setRentalRequest(request);
        contract.setStartDate(request.getDesiredStartDate());
        contract.setEndDate(request.getDesiredEndDate());
        contract.setMonthlyRent(request.getProperty().getMonthlyRent());
        contract.setElectricityPrice(request.getProperty().getElectricityPrice());
        contract.setWaterPrice(request.getProperty().getWaterPrice());
        contract.setStatus(ContractStatus.ACTIVE);
        Contract savedContract = contractRepository.save(contract);
        request.getProperty().setStatus(PropertyStatus.RENTED);
        notificationService.create(request.getCustomer(), "Yêu cầu thuê được duyệt",
                "Yêu cầu thuê " + request.getProperty().getTitle() + " đã được duyệt.");
        return toResponse(request, savedContract.getId());
    }

    @Override
    @Transactional
    public BookingResponse rejectBooking(Long bookingId) {
        RentalRequest request = findHostRequest(bookingId);
        if (request.getStatus() != RentalRequestStatus.PENDING) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        request.setStatus(RentalRequestStatus.REJECTED);
        request.setProcessedAt(Instant.now());
        notificationService.create(request.getCustomer(), "Yêu cầu thuê bị từ chối",
                "Yêu cầu thuê " + request.getProperty().getTitle() + " đã bị từ chối.");
        return toResponse(request, null);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Long userId = currentUserService.getCurrentUserId();
        RentalRequest request = rentalRequestRepository.findByIdAndCustomerId(bookingId, userId)
                .orElseGet(() -> rentalRequestRepository.findByIdAndPropertyOwnerId(bookingId, userId)
                        .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND))));
        if (request.getStatus() != RentalRequestStatus.PENDING
                && request.getStatus() != RentalRequestStatus.APPROVED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        boolean isCustomer = request.getCustomer().getId().equals(userId);
        Contract contract = contractRepository.findByRentalRequestId(request.getId()).orElse(null);
        if (contract != null && contract.getCheckedInAt() != null) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        request.setStatus(RentalRequestStatus.CANCELLED);
        request.setProcessedAt(Instant.now());
        if (contract != null) {
            contract.setStatus(ContractStatus.TERMINATED);
            request.getProperty().setStatus(PropertyStatus.PUBLISHED);
        }
        User recipient = isCustomer ? request.getProperty().getOwner() : request.getCustomer();
        notificationService.create(recipient, "Yêu cầu thuê đã hủy",
                "Yêu cầu thuê " + request.getProperty().getTitle() + " đã được hủy.");
        return toResponse(request, contract == null ? null : contract.getId());
    }

    @Override
    @Transactional
    public void checkin(Long bookingId) {
        Contract contract = findHostContract(bookingId);
        if (contract.getStatus() != ContractStatus.ACTIVE || contract.getCheckedInAt() != null
                || LocalDate.now().isBefore(contract.getStartDate()) || LocalDate.now().isAfter(contract.getEndDate())) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        contract.setCheckedInAt(Instant.now());
        notificationService.create(contract.getCustomer(), "Đã nhận phòng",
                "Chủ nhà đã xác nhận bạn nhận phòng " + contract.getProperty().getTitle());
    }

    @Override
    @Transactional
    public void checkout(Long bookingId) {
        Contract contract = findHostContract(bookingId);
        if (contract.getStatus() != ContractStatus.ACTIVE || contract.getCheckedInAt() == null
                || contract.getCheckedOutAt() != null) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        contract.setCheckedOutAt(Instant.now());
        contract.setStatus(ContractStatus.ENDED);
        contract.getProperty().setStatus(PropertyStatus.PUBLISHED);
        notificationService.create(contract.getCustomer(), "Đã trả phòng",
                "Chủ nhà đã xác nhận bạn trả phòng " + contract.getProperty().getTitle());
    }

    @Override
    public List<IncomeMonthResponse> getIncomeStatistics(int year) {
        if (year < 2000 || year > LocalDate.now().getYear() + 5) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Long ownerId = currentUserService.getCurrentUserId();
        List<com.smarthomerentalplatform.repository.entity.Payment> payments = paymentRepository
                .findByInvoiceContractPropertyOwnerIdAndStatusAndInvoiceBillingPeriodBetween(ownerId,
                        PaymentStatus.CONFIRMED, LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        java.util.Map<YearMonth, BigDecimal> incomeByMonth = new java.util.HashMap<>();
        for (com.smarthomerentalplatform.repository.entity.Payment payment : payments) {
            YearMonth month = YearMonth.from(payment.getInvoice().getBillingPeriod());
            incomeByMonth.merge(month, payment.getAmount(), BigDecimal::add);
        }
        List<IncomeMonthResponse> result = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(year, month);
            result.add(new IncomeMonthResponse(yearMonth,
                    incomeByMonth.getOrDefault(yearMonth, BigDecimal.ZERO.setScale(2))));
        }
        return result;
    }

    private RentalRequest findHostRequest(Long bookingId) {
        validateId(bookingId);
        return rentalRequestRepository.findByIdAndPropertyOwnerId(bookingId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
    }

    private Contract findHostContract(Long bookingId) {
        validateId(bookingId);
        Long ownerId = currentUserService.getCurrentUserId();
        return contractRepository.findByRentalRequestIdAndPropertyOwnerId(bookingId, ownerId)
                .or(() -> contractRepository.findByIdAndPropertyOwnerId(bookingId, ownerId))
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
    }

    private void validateId(Long id) {
        if (id == null || id < 1) throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private PageRequest pageRequest(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private PageResponse<BookingResponse> toPage(Page<RentalRequest> page) {
        List<BookingResponse> content = new ArrayList<>();
        for (RentalRequest request : page.getContent()) {
            Long contractId = contractRepository.findByRentalRequestId(request.getId()).map(Contract::getId).orElse(null);
            content.add(toResponse(request, contractId));
        }
        return new PageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    private BookingResponse toResponse(RentalRequest request, Long contractId) {
        return new BookingResponse(request.getId(), request.getProperty().getId(), request.getProperty().getTitle(),
                request.getCustomer().getId(), request.getCustomer().getFullName(), request.getDesiredStartDate(),
                request.getDesiredEndDate(), request.getMessage(), request.getStatus(), contractId);
    }
}
