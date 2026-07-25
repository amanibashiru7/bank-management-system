package com.bank.bms.service;

import com.bank.bms.dto.CustomerDto;
import com.bank.bms.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {
    Page<Customer> findAll(String query, Pageable pageable);
    Customer findById(Long id);
    Customer create(CustomerDto dto);
    Customer update(Long id, CustomerDto dto);
    void delete(Long id);
    long countActive();
    long countAll();
}
