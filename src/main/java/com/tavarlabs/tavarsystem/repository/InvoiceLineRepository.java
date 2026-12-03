package com.tavarlabs.tavarsystem.repository;

import com.tavarlabs.tavarsystem.entity.InvoiceLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceLineRepository extends JpaRepository<InvoiceLine, Long> {
}
