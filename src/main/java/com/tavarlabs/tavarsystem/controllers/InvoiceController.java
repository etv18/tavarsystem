package com.tavarlabs.tavarsystem.controllers;

import com.tavarlabs.tavarsystem.dtos.invoice.CreateInvoiceRequest;
import com.tavarlabs.tavarsystem.dtos.invoice.InvoiceResponse;
import com.tavarlabs.tavarsystem.service.InvoiceService;
import com.tavarlabs.tavarsystem.utils.AppKeywords;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = AppKeywords.apiUrlPfx + "/invoice")
public class InvoiceController {
    private final InvoiceService invoiceService;

    @PostMapping
    public InvoiceResponse create(
            @Valid @RequestBody  CreateInvoiceRequest request
    ){
        return invoiceService.createInvoice(request);
    }
}
