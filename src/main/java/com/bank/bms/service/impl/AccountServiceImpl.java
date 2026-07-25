package com.bank.bms.service.impl;

import com.bank.bms.dto.AccountDto;
import com.bank.bms.entity.Account;
import com.bank.bms.entity.AccountStatus;
import com.bank.bms.entity.Customer;
import com.bank.bms.exception.ResourceNotFoundException;
import com.bank.bms.repository.AccountRepository;
import com.bank.bms.service.AccountService;
import com.bank.bms.service.ActivityLogService;
import com.bank.bms.service.CustomerService;
import com.bank.bms.util.ReferenceGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerService customerService;
    private final ActivityLogService activityLogService;

    public AccountServiceImpl(AccountRepository accountRepository, CustomerService customerService,
                              ActivityLogService activityLogService) {
        this.accountRepository = accountRepository;
        this.customerService = customerService;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Account> findAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return accountRepository.search(query.trim(), pageable);
        }
        return accountRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    @Override
    public Account openAccount(AccountDto dto) {
        Customer customer = customerService.findById(dto.getCustomerId());
        String accountNumber;
        do {
            accountNumber = ReferenceGenerator.accountNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        BigDecimal opening = dto.getOpeningBalance() != null ? dto.getOpeningBalance() : BigDecimal.ZERO;

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .customer(customer)
                .accountType(dto.getAccountType())
                .balance(opening)
                .status(AccountStatus.ACTIVE)
                .build();
        Account saved = accountRepository.save(account);
        activityLogService.log("system", "OPEN_ACCOUNT",
                "Opened " + saved.getAccountType() + " account " + saved.getAccountNumber());
        return saved;
    }

    @Override
    public void changeStatus(Long id, AccountStatus status) {
        Account account = findById(id);
        account.setStatus(status);
        accountRepository.save(account);
        activityLogService.log("system", "ACCOUNT_STATUS",
                "Account " + account.getAccountNumber() + " set to " + status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return accountRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(AccountStatus status) {
        return accountRepository.countByStatus(status);
    }
}
