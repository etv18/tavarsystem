package com.tavarlabs.tavarsystem.repository;

import com.tavarlabs.tavarsystem.entity.InvoiceHeader;
import com.tavarlabs.tavarsystem.entity.TaxType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceHeaderRepository extends JpaRepository<InvoiceHeader, Long> {
}
