package com.tavarlabs.tavarsystem.mappers;

import com.tavarlabs.tavarsystem.dtos.customer.CustomerInvoiceResponse;
import com.tavarlabs.tavarsystem.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CustomerMapper {
    @Mapping(source = "individual.firstName", target = "firstName")
    @Mapping(source = "individual.lastName", target = "lastName")
    CustomerInvoiceResponse toCustomerInvoiceResponse(Customer customer);
}
