package com.bank.bms.service.impl;

import com.bank.bms.dto.CustomerDto;
import com.bank.bms.entity.AccountStatus;
import com.bank.bms.entity.Customer;
import com.bank.bms.entity.CustomerStatus;
import com.bank.bms.exception.BusinessException;
import com.bank.bms.exception.ResourceNotFoundException;
import com.bank.bms.mapper.CustomerMapper;
import com.bank.bms.repository.AccountRepository;
import com.bank.bms.repository.CustomerRepository;
import com.bank.bms.service.ActivityLogService;
import com.bank.bms.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CustomerMapper customerMapper;
    private final ActivityLogService activityLogService;

    public CustomerServiceImpl(CustomerRepository customerRepository, AccountRepository accountRepository,
                               CustomerMapper customerMapper, ActivityLogService activityLogService) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.customerMapper = customerMapper;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Customer> findAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return customerRepository.search(query.trim(), pageable);
        }
        return customerRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    }

    @Override
    public Customer create(CustomerDto dto) {
        if (customerRepository.existsByNationalId(dto.getNationalId())) {
            throw new BusinessException("A customer with National ID " + dto.getNationalId() + " already exists");
        }
        Customer customer = new Customer();
        customerMapper.updateEntity(customer, dto);
        if (customer.getStatus() == null) {
            customer.setStatus(CustomerStatus.ACTIVE);
        }
        Customer saved = customerRepository.save(customer);
        activityLogService.log("system", "CREATE_CUSTOMER", "Registered customer " + saved.getFullName());
        return saved;
    }

    @Override
    public Customer update(Long id, CustomerDto dto) {
        Customer customer = findById(id);
        if (!customer.getNationalId().equals(dto.getNationalId())
                && customerRepository.existsByNationalId(dto.getNationalId())) {
            throw new BusinessException("Another customer with National ID " + dto.getNationalId() + " already exists");
        }
        customerMapper.updateEntity(customer, dto);
        Customer saved = customerRepository.save(customer);
        activityLogService.log("system", "UPDATE_CUSTOMER", "Updated customer " + saved.getFullName());
        return saved;
    }

    @Override
    public void delete(Long id) {
        Customer customer = findById(id);
        long activeAccounts = accountRepository.countByCustomerIdAndStatusNot(id, AccountStatus.CLOSED);
        if (activeAccounts > 0) {
            throw new BusinessException("Cannot delete customer with active (non-closed) accounts");
        }
        customerRepository.delete(customer);
        activityLogService.log("system", "DELETE_CUSTOMER", "Deleted customer " + customer.getFullName());
    }

    @Override
    @Transactional(readOnly = true)
    public long countActive() {
        return customerRepository.countByStatus(CustomerStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return customerRepository.count();
    }
}
