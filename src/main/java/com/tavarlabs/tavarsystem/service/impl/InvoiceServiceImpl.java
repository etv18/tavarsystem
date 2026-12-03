package com.tavarlabs.tavarsystem.service.impl;

import com.tavarlabs.tavarsystem.dtos.invoice.CreateInvoiceRequest;
import com.tavarlabs.tavarsystem.dtos.invoice.InvoiceResponse;
import com.tavarlabs.tavarsystem.entity.InvoiceHeader;
import com.tavarlabs.tavarsystem.repository.InvoiceHeaderRepository;
import com.tavarlabs.tavarsystem.repository.InvoiceLineRepository;
import com.tavarlabs.tavarsystem.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {
    private final InvoiceHeaderRepository invHeaderRepo;
    private final InvoiceLineRepository invLineRepo;

    @Override
    public InvoiceResponse createInvoice(CreateInvoiceRequest request) {
        // TODO: implement functions for calculated values or values with dependency objects
        InvoiceHeader invoice = InvoiceHeader.builder()
                .code("")
                .customer(null)
                .user(null)
                .ncf("")
                .ncfType(null)
                .ecfStatus(null)
                .subtotal(BigDecimal.ZERO)
                .totalItbis(BigDecimal.ZERO)
                .totalExempt(BigDecimal.ZERO)
                .totalDiscount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                .currency("DOP") // DEFAULT FOR NOW
                .paymentStatus(null)
                .lines(null)
                .build();

        return null;
    }
}
