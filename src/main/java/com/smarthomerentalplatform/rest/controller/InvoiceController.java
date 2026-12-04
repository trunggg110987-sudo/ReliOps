package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.ReportPaymentRequest;
import com.smarthomerentalplatform.model.response.InvoiceResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PaymentResponse;
import com.smarthomerentalplatform.rest.api.InvoiceApi;
import com.smarthomerentalplatform.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class InvoiceController implements InvoiceApi {
    private final BillingService billingService;

    @Override
    public ResponseEntity<PageResponse<InvoiceResponse>> getMyInvoices(int page, int size) {
        return ResponseEntity.ok(billingService.getMyInvoices(page, size));
    }

    @Override
    public ResponseEntity<InvoiceResponse> getInvoice(Long invoiceId) {
        return ResponseEntity.ok(billingService.getInvoice(invoiceId));
    }

    @Override
    public ResponseEntity<PaymentResponse> reportPayment(Long invoiceId, ReportPaymentRequest request) {
        return ResponseEntity.ok(billingService.reportPayment(invoiceId, request));
    }
}
