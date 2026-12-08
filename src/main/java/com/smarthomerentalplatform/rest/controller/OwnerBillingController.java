package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.CreateInvoiceRequest;
import com.smarthomerentalplatform.model.request.RejectPaymentRequest;
import com.smarthomerentalplatform.model.response.InvoiceResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PaymentResponse;
import com.smarthomerentalplatform.rest.api.OwnerBillingApi;
import com.smarthomerentalplatform.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OwnerBillingController implements OwnerBillingApi {
    private final BillingService billingService;

    @Override
    public ResponseEntity<PageResponse<InvoiceResponse>> getOwnerInvoices(int page, int size) {
        return ResponseEntity.ok(billingService.getOwnerInvoices(page, size));
    }

    @Override
    public ResponseEntity<InvoiceResponse> createInvoice(Long contractId, CreateInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billingService.createInvoice(contractId, request));
    }

    @Override
    public ResponseEntity<PaymentResponse> confirmPayment(Long paymentId) {
        return ResponseEntity.ok(billingService.confirmPayment(paymentId));
    }

    @Override
    public ResponseEntity<PaymentResponse> rejectPayment(Long paymentId, RejectPaymentRequest request) {
        return ResponseEntity.ok(billingService.rejectPayment(paymentId, request));
    }
}
