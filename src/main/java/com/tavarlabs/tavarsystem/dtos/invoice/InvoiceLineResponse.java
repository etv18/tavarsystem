package com.tavarlabs.tavarsystem.dtos.invoice;

import com.tavarlabs.tavarsystem.dtos.item.ItemInvoiceLineResponse;

import java.math.BigDecimal;
import java.util.UUID;

public record InvoiceLineResponse(
        UUID publicId,
        ItemInvoiceLineResponse item,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal discountRate,
        BigDecimal discountAmount,
        BigDecimal taxRate,
        BigDecimal lineTotal,
        BigDecimal lineItbis
){}
