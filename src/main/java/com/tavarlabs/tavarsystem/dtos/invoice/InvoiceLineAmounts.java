package com.tavarlabs.tavarsystem.dtos.invoice;

import java.math.BigDecimal;

public record InvoiceLineAmounts(
        BigDecimal gross,
        BigDecimal discountAmount,
        BigDecimal taxable,
        BigDecimal taxAmount,
        BigDecimal total
){}
