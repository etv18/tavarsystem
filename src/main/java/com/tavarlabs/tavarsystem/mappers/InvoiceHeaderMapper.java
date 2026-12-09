package com.tavarlabs.tavarsystem.mappers;

import com.tavarlabs.tavarsystem.dtos.invoice.InvoiceResponse;
import com.tavarlabs.tavarsystem.entity.InvoiceHeader;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        /*unmappedTargetPolicy = ReportingPolicy.IGNORE*/
        uses = { InvoiceLineMapper.class, CustomerMapper.class }
)
public interface InvoiceHeaderMapper {
    @Mapping(source = "user.username", target = "username")
    InvoiceResponse toInvoiceResponse(InvoiceHeader header);
}
