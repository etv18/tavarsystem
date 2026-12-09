package com.tavarlabs.tavarsystem.dtos.customer;

import java.util.UUID;

public record CustomerInvoiceResponse(
        UUID publicId,
        String firstName,
        String lastName
) {}
