package com.exam.account.repository;

import com.exam.account.entity.CustomerEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository
        extends JpaRepository<CustomerEntity, Long> {

    boolean existsByCustomerMobile(String customerMobile);

    boolean existsByCustomerEmail(String customerEmail);
}