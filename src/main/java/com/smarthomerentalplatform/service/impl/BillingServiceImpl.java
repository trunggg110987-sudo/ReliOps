package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.request.CreateInvoiceRequest;
import com.smarthomerentalplatform.model.request.RejectPaymentRequest;
import com.smarthomerentalplatform.model.request.ReportPaymentRequest;
import com.smarthomerentalplatform.model.response.InvoiceResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PaymentResponse;
import com.smarthomerentalplatform.repository.ContractRepository;
import com.smarthomerentalplatform.repository.InvoiceRepository;
import com.smarthomerentalplatform.repository.PaymentRepository;
import com.smarthomerentalplatform.repository.entity.Contract;
import com.smarthomerentalplatform.repository.entity.Invoice;
import com.smarthomerentalplatform.repository.entity.Payment;
import com.smarthomerentalplatform.repository.status.ContractStatus;
import com.smarthomerentalplatform.repository.status.InvoiceStatus;
import com.smarthomerentalplatform.repository.status.PaymentStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.BillingService;
import com.smarthomerentalplatform.service.NotificationService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {
    private final ContractRepository contractRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public InvoiceResponse createInvoice(Long contractId, CreateInvoiceRequest request) {
        validateId(contractId);
        if (request == null || request.getBillingPeriod() == null || request.getCurrentElectricityIndex() == null
                || request.getCurrentWaterIndex() == null || request.getOtherFees() == null || request.getDueDate() == null
                || !request.getBillingPeriod().equals(request.getBillingPeriod().withDayOfMonth(1))
                || request.getBillingPeriod().isAfter(LocalDate.now().withDayOfMonth(1))
                || request.getDueDate().isBefore(LocalDate.now()) || request.getOtherFees().signum() < 0
                || request.getCurrentElectricityIndex().signum() < 0 || request.getCurrentWaterIndex().signum() < 0) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Contract contract = contractRepository.findByIdAndPropertyOwnerId(
                        contractId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.CONTRACT_NOT_FOUND)));
        if (contract.getStatus() == ContractStatus.TERMINATED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        LocalDate monthStart = request.getBillingPeriod();
        LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
        LocalDate periodStart = contract.getStartDate().isAfter(monthStart) ? contract.getStartDate() : monthStart;
        LocalDate periodEnd = contract.getEndDate().isBefore(monthEnd) ? contract.getEndDate() : monthEnd;
        if (periodEnd.isBefore(periodStart) || invoiceRepository.findByContractIdAndBillingPeriod(contractId, monthStart).isPresent()) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Optional<Invoice> previousInvoice = invoiceRepository
                .findFirstByContractIdAndBillingPeriodBeforeOrderByBillingPeriodDesc(contractId, monthStart);
        BigDecimal previousElectricity = previousInvoice.map(Invoice::getCurrentElectricityIndex).orElse(BigDecimal.ZERO);
        BigDecimal previousWater = previousInvoice.map(Invoice::getCurrentWaterIndex).orElse(BigDecimal.ZERO);
        BigDecimal currentElectricity = request.getCurrentElectricityIndex();
        BigDecimal currentWater = request.getCurrentWaterIndex();
        if (currentElectricity.compareTo(previousElectricity) < 0 || currentWater.compareTo(previousWater) < 0) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        long occupiedDays = java.time.temporal.ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
        BigDecimal rent = contract.getMonthlyRent().multiply(BigDecimal.valueOf(occupiedDays))
                .divide(BigDecimal.valueOf(YearMonth.from(monthStart).lengthOfMonth()), 2, RoundingMode.HALF_UP);
        BigDecimal electricity = currentElectricity.subtract(previousElectricity)
                .multiply(contract.getElectricityPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal water = currentWater.subtract(previousWater)
                .multiply(contract.getWaterPrice()).setScale(2, RoundingMode.HALF_UP);
        Invoice invoice = new Invoice();
        invoice.setContract(contract);
        invoice.setBillingPeriod(monthStart);
        invoice.setRentAmount(rent);
        invoice.setPreviousElectricityIndex(previousElectricity);
        invoice.setCurrentElectricityIndex(currentElectricity);
        invoice.setElectricityAmount(electricity);
        invoice.setPreviousWaterIndex(previousWater);
        invoice.setCurrentWaterIndex(currentWater);
        invoice.setWaterAmount(water);
        invoice.setOtherFees(request.getOtherFees().setScale(2, RoundingMode.HALF_UP));
        invoice.setTotalAmount(rent.add(electricity).add(water).add(invoice.getOtherFees()));
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setIssuedAt(Instant.now());
        invoice.setDueDate(request.getDueDate());
        return toResponse(invoiceRepository.save(invoice));
    }

    @Override
    public InvoiceResponse getInvoice(Long invoiceId) {
        validateId(invoiceId);
        Long userId = currentUserService.getCurrentUserId();
        Invoice invoice = invoiceRepository.findByIdAndContractCustomerId(invoiceId, userId)
                .or(() -> invoiceRepository.findByIdAndContractPropertyOwnerId(invoiceId, userId))
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.INVOICE_NOT_FOUND)));
        return toResponse(invoice);
    }

    @Override
    public PageResponse<InvoiceResponse> getMyInvoices(int page, int size) {
        validatePage(page, size);
        return toPage(invoiceRepository.findByContractCustomerIdOrderByBillingPeriodDesc(
                currentUserService.getCurrentUserId(), pageRequest(page, size)));
    }

    @Override
    public PageResponse<InvoiceResponse> getOwnerInvoices(int page, int size) {
        validatePage(page, size);
        return toPage(invoiceRepository.findByContractPropertyOwnerIdOrderByBillingPeriodDesc(
                currentUserService.getCurrentUserId(), pageRequest(page, size)));
    }

    @Override
    @Transactional
    public PaymentResponse reportPayment(Long invoiceId, ReportPaymentRequest request) {
        validateId(invoiceId);
        if (request == null || request.getAmount() == null || request.getAmount().signum() <= 0
                || (request.getNote() != null && request.getNote().length() > 500)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Invoice invoice = invoiceRepository.findByIdAndContractCustomerId(invoiceId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.INVOICE_NOT_FOUND)));
        if (request.getAmount().compareTo(invoice.getTotalAmount()) != 0
                || (invoice.getStatus() != InvoiceStatus.UNPAID && invoice.getStatus() != InvoiceStatus.OVERDUE)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Payment payment = paymentRepository.findByInvoiceId(invoiceId).orElseGet(Payment::new);
        if (payment.getStatus() != null && payment.getStatus() != PaymentStatus.REJECTED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        payment.setInvoice(invoice);
        payment.setAmount(request.getAmount());
        payment.setStatus(PaymentStatus.REPORTED);
        payment.setReportedAt(Instant.now());
        payment.setConfirmedAt(null);
        payment.setRejectionReason(null);
        payment.setNote(request.getNote() == null ? null : request.getNote().trim());
        invoice.setStatus(InvoiceStatus.PAYMENT_REPORTED);
        Payment saved = paymentRepository.save(payment);
        notificationService.create(invoice.getContract().getProperty().getOwner(), "Đã nhận báo cáo thanh toán",
                "Khách thuê đã báo thanh toán hóa đơn " + invoice.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse confirmPayment(Long paymentId) {
        Payment payment = findOwnerPayment(paymentId);
        if (payment.getStatus() != PaymentStatus.REPORTED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        payment.setStatus(PaymentStatus.CONFIRMED);
        payment.setConfirmedAt(Instant.now());
        payment.setRejectionReason(null);
        payment.getInvoice().setStatus(InvoiceStatus.PAID);
        notificationService.create(payment.getInvoice().getContract().getCustomer(), "Thanh toán đã xác nhận",
                "Hóa đơn " + payment.getInvoice().getId() + " đã được thanh toán.");
        return toResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse rejectPayment(Long paymentId, RejectPaymentRequest request) {
        if (request == null || !StringUtils.hasText(request.getReason()) || request.getReason().length() > 500) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Payment payment = findOwnerPayment(paymentId);
        if (payment.getStatus() != PaymentStatus.REPORTED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        payment.setStatus(PaymentStatus.REJECTED);
        payment.setConfirmedAt(null);
        payment.setRejectionReason(request.getReason().trim());
        payment.getInvoice().setStatus(payment.getInvoice().getDueDate().isBefore(LocalDate.now())
                ? InvoiceStatus.OVERDUE : InvoiceStatus.UNPAID);
        notificationService.create(payment.getInvoice().getContract().getCustomer(), "Báo cáo thanh toán bị từ chối",
                "Hóa đơn " + payment.getInvoice().getId() + ": " + payment.getRejectionReason());
        return toResponse(payment);
    }

    private Payment findOwnerPayment(Long paymentId) {
        validateId(paymentId);
        return paymentRepository.findByIdAndInvoiceContractPropertyOwnerId(
                        paymentId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PAYMENT_NOT_FOUND)));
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
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "billingPeriod"));
    }

    private PageResponse<InvoiceResponse> toPage(Page<Invoice> page) {
        List<InvoiceResponse> content = new ArrayList<>();
        for (Invoice invoice : page.getContent()) content.add(toResponse(invoice));
        return new PageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    private InvoiceResponse toResponse(Invoice invoice) {
        PaymentResponse payment = paymentRepository.findByInvoiceId(invoice.getId()).map(this::toResponse).orElse(null);
        return new InvoiceResponse(invoice.getId(), invoice.getContract().getId(), invoice.getContract().getProperty().getId(),
                invoice.getContract().getProperty().getTitle(), invoice.getBillingPeriod(), invoice.getRentAmount(),
                invoice.getPreviousElectricityIndex(), invoice.getCurrentElectricityIndex(), invoice.getElectricityAmount(),
                invoice.getPreviousWaterIndex(), invoice.getCurrentWaterIndex(), invoice.getWaterAmount(), invoice.getOtherFees(),
                invoice.getTotalAmount(), effectiveInvoiceStatus(invoice), invoice.getIssuedAt(), invoice.getDueDate(), payment);
    }

    private InvoiceStatus effectiveInvoiceStatus(Invoice invoice) {
        if (invoice.getStatus() == InvoiceStatus.UNPAID && invoice.getDueDate().isBefore(LocalDate.now())) {
            return InvoiceStatus.OVERDUE;
        }
        return invoice.getStatus();
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getAmount(), payment.getStatus(), payment.getReportedAt(),
                payment.getConfirmedAt(), payment.getRejectionReason(), payment.getNote());
    }
}
