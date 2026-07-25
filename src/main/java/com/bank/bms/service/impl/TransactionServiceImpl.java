package com.bank.bms.service.impl;

import com.bank.bms.dto.TransactionRequest;
import com.bank.bms.entity.Account;
import com.bank.bms.entity.AccountStatus;
import com.bank.bms.entity.Transaction;
import com.bank.bms.entity.TransactionType;
import com.bank.bms.exception.BusinessException;
import com.bank.bms.exception.ResourceNotFoundException;
import com.bank.bms.repository.AccountRepository;
import com.bank.bms.repository.TransactionRepository;
import com.bank.bms.service.ActivityLogService;
import com.bank.bms.service.TransactionService;
import com.bank.bms.util.ReferenceGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ActivityLogService activityLogService;

    public TransactionServiceImpl(AccountRepository accountRepository,
                                  TransactionRepository transactionRepository,
                                  ActivityLogService activityLogService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.activityLogService = activityLogService;
    }

    private Account getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    @Override
    public Transaction deposit(TransactionRequest req, String performedBy) {
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Deposit amount must be greater than zero");
        }
        Account account = getAccount(req.getAccountNumber());
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BusinessException("Closed accounts cannot receive transactions");
        }
        account.setBalance(account.getBalance().add(req.getAmount()));
        accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .referenceNumber(ReferenceGenerator.transactionReference())
                .accountNumber(account.getAccountNumber())
                .type(TransactionType.DEPOSIT)
                .amount(req.getAmount())
                .balanceAfter(account.getBalance())
                .description(req.getDescription())
                .performedBy(performedBy)
                .build();
        Transaction saved = transactionRepository.save(tx);
        activityLogService.log(performedBy, "DEPOSIT",
                "Deposited " + req.getAmount() + " to " + account.getAccountNumber());
        return saved;
    }

    @Override
    public Transaction withdraw(TransactionRequest req, String performedBy) {
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Withdrawal amount must be greater than zero");
        }
        Account account = getAccount(req.getAccountNumber());
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BusinessException("Closed accounts cannot perform transactions");
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            throw new BusinessException("Frozen accounts cannot perform withdrawals");
        }
        if (account.getBalance().compareTo(req.getAmount()) < 0) {
            throw new BusinessException("Insufficient funds. Available balance: " + account.getBalance());
        }
        account.setBalance(account.getBalance().subtract(req.getAmount()));
        accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .referenceNumber(ReferenceGenerator.transactionReference())
                .accountNumber(account.getAccountNumber())
                .type(TransactionType.WITHDRAWAL)
                .amount(req.getAmount())
                .balanceAfter(account.getBalance())
                .description(req.getDescription())
                .performedBy(performedBy)
                .build();
        Transaction saved = transactionRepository.save(tx);
        activityLogService.log(performedBy, "WITHDRAWAL",
                "Withdrew " + req.getAmount() + " from " + account.getAccountNumber());
        return saved;
    }

    @Override
    public Transaction transfer(TransactionRequest req, String performedBy) {
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Transfer amount must be greater than zero");
        }
        if (req.getTargetAccountNumber() == null || req.getTargetAccountNumber().isBlank()) {
            throw new BusinessException("Target account is required for a transfer");
        }
        if (req.getAccountNumber().equals(req.getTargetAccountNumber())) {
            throw new BusinessException("Cannot transfer to the same account");
        }
        Account from = getAccount(req.getAccountNumber());
        Account to = getAccount(req.getTargetAccountNumber());

        if (from.getStatus() == AccountStatus.CLOSED || to.getStatus() == AccountStatus.CLOSED) {
            throw new BusinessException("Closed accounts cannot participate in transfers");
        }
        if (from.getStatus() == AccountStatus.FROZEN) {
            throw new BusinessException("Frozen accounts cannot perform transfers");
        }
        if (from.getBalance().compareTo(req.getAmount()) < 0) {
            throw new BusinessException("Insufficient funds. Available balance: " + from.getBalance());
        }

        from.setBalance(from.getBalance().subtract(req.getAmount()));
        to.setBalance(to.getBalance().add(req.getAmount()));
        accountRepository.save(from);
        accountRepository.save(to);

        String ref = ReferenceGenerator.transactionReference();

        Transaction out = Transaction.builder()
                .referenceNumber(ref + "-OUT")
                .accountNumber(from.getAccountNumber())
                .counterpartyAccount(to.getAccountNumber())
                .type(TransactionType.TRANSFER_OUT)
                .amount(req.getAmount())
                .balanceAfter(from.getBalance())
                .description(req.getDescription())
                .performedBy(performedBy)
                .build();

        Transaction in = Transaction.builder()
                .referenceNumber(ref + "-IN")
                .accountNumber(to.getAccountNumber())
                .counterpartyAccount(from.getAccountNumber())
                .type(TransactionType.TRANSFER_IN)
                .amount(req.getAmount())
                .balanceAfter(to.getBalance())
                .description(req.getDescription())
                .performedBy(performedBy)
                .build();

        transactionRepository.save(in);
        Transaction savedOut = transactionRepository.save(out);
        activityLogService.log(performedBy, "TRANSFER",
                "Transferred " + req.getAmount() + " from " + from.getAccountNumber()
                        + " to " + to.getAccountNumber());
        return savedOut;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> findByAccount(String accountNumber) {
        return transactionRepository.findByAccountNumberOrderByCreatedAtDesc(accountNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Transaction> findAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return transactionRepository.search(query.trim(), pageable);
        }
        return transactionRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> recent() {
        return transactionRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Transaction findById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id " + id));
    }
}
