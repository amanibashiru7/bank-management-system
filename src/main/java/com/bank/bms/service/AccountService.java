package com.bank.bms.service;

import com.bank.bms.dto.AccountDto;
import com.bank.bms.entity.Account;
import com.bank.bms.entity.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccountService {
    Page<Account> findAll(String query, Pageable pageable);
    Account findById(Long id);
    Account findByAccountNumber(String accountNumber);
    Account openAccount(AccountDto dto);
    void changeStatus(Long id, AccountStatus status);
    long countAll();
    long countByStatus(AccountStatus status);
}
