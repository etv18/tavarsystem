package com.tavarlabs.tavarsystem.mappers;

import com.tavarlabs.tavarsystem.dtos.invoice.InvoiceLineResponse;
import com.tavarlabs.tavarsystem.entity.InvoiceLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        /*unmappedTargetPolicy = ReportingPolicy.IGNORE*/
        uses = { ItemMapper.class }
)
public interface InvoiceLineMapper {
    @Mapping(source = "taxType.rate", target = "taxRate")
    InvoiceLineResponse toInvoiceLineResponse(InvoiceLine line);
}
