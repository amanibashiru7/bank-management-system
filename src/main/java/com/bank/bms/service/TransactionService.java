package com.bank.bms.service;

import com.bank.bms.dto.TransactionRequest;
import com.bank.bms.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface TransactionService {
    Transaction deposit(TransactionRequest req, String performedBy);
    Transaction withdraw(TransactionRequest req, String performedBy);
    Transaction transfer(TransactionRequest req, String performedBy);
    List<Transaction> findByAccount(String accountNumber);
    Page<Transaction> findAll(String query, Pageable pageable);
    List<Transaction> recent();
    Transaction findById(Long id);
}
