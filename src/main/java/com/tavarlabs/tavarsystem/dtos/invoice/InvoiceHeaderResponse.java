package com.tavarlabs.tavarsystem.dtos.invoice;

import com.tavarlabs.tavarsystem.dtos.customer.CustomerInvoiceResponse;
import com.tavarlabs.tavarsystem.enums.EcfStatus;
import com.tavarlabs.tavarsystem.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceHeaderResponse(
    String code,
    CustomerInvoiceResponse customer,
    String username,
    String ncf,
    EcfStatus ecfStatus,
    BigDecimal subtotal,
    BigDecimal totalItbis,
    BigDecimal totalExempt,
    BigDecimal totalDiscount,
    BigDecimal totalAmount,
    String currency,
    PaymentStatus paymentStatus,
    LocalDateTime voidedAt
){}
