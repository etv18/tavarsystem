package com.tavarlabs.tavarsystem.service;

import com.tavarlabs.tavarsystem.dtos.invoice.CreateInvoiceRequest;
import com.tavarlabs.tavarsystem.dtos.invoice.InvoiceResponse;

public interface InvoiceService {
    InvoiceResponse createInvoice(CreateInvoiceRequest request);
}
