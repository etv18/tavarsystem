package com.tavarlabs.tavarsystem.dtos.invoice;

import java.math.BigDecimal;

public record InvoiceHeaderTotals(
        BigDecimal subtotal,
        BigDecimal totalTax,
        BigDecimal totalExempt,
        BigDecimal totalDiscount,
        BigDecimal totalAmount
) {}
