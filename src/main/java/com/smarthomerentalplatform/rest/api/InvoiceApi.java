package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.ReportPaymentRequest;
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

@RequestMapping("/api/v1/invoices")
public interface InvoiceApi {
    @GetMapping("/my-invoices")
    ResponseEntity<PageResponse<InvoiceResponse>> getMyInvoices(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{invoiceId}")
    ResponseEntity<InvoiceResponse> getInvoice(@PathVariable Long invoiceId);

    @PostMapping("/{invoiceId}/payments")
    ResponseEntity<PaymentResponse> reportPayment(
            @PathVariable Long invoiceId, @Valid @RequestBody ReportPaymentRequest request);
}
