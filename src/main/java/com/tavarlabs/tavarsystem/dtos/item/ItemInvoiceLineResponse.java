package com.tavarlabs.tavarsystem.dtos.item;

import java.util.UUID;

public record ItemInvoiceLineResponse(
        UUID publicId,
        String code,
        String name
) {}
