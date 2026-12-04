package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.CreateInvoiceRequest;
import com.smarthomerentalplatform.model.request.RejectPaymentRequest;
import com.smarthomerentalplatform.model.response.InvoiceResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PaymentResponse;
import com.smarthomerentalplatform.util.AppConstant;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/owner")
public interface OwnerBillingApi {
    @GetMapping("/invoices")
    ResponseEntity<PageResponse<InvoiceResponse>> getOwnerInvoices(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @PostMapping("/contracts/{contractId}/invoices")
    ResponseEntity<InvoiceResponse> createInvoice(
            @PathVariable Long contractId, @Valid @RequestBody CreateInvoiceRequest request);

    @PostMapping("/payments/{paymentId}/confirm")
    ResponseEntity<PaymentResponse> confirmPayment(@PathVariable Long paymentId);

    @PostMapping("/payments/{paymentId}/reject")
    ResponseEntity<PaymentResponse> rejectPayment(
            @PathVariable Long paymentId, @Valid @RequestBody RejectPaymentRequest request);
}
