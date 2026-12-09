package com.tavarlabs.tavarsystem.repository;

import com.tavarlabs.tavarsystem.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @Query("SELECT c FROM Customer c WHERE c.publicId = :publicId AND c.deleted = false")
    Optional<Customer> findUndeletedCustomerByPublicId(UUID publicId);

    Optional<Customer> findCustomerByPublicId(UUID publicId);
}
