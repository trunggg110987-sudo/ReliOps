package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.request.CreateInvoiceRequest;
import com.smarthomerentalplatform.model.request.RejectPaymentRequest;
import com.smarthomerentalplatform.model.request.ReportPaymentRequest;
import com.smarthomerentalplatform.model.response.InvoiceResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.PaymentResponse;

public interface BillingService {
    InvoiceResponse createInvoice(Long contractId, CreateInvoiceRequest request);
    InvoiceResponse getInvoice(Long invoiceId);
    PageResponse<InvoiceResponse> getMyInvoices(int page, int size);
    PageResponse<InvoiceResponse> getOwnerInvoices(int page, int size);
    PaymentResponse reportPayment(Long invoiceId, ReportPaymentRequest request);
    PaymentResponse confirmPayment(Long paymentId);
    PaymentResponse rejectPayment(Long paymentId, RejectPaymentRequest request);
}
