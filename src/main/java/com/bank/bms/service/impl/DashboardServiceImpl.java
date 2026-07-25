package com.bank.bms.service.impl;

import com.bank.bms.dto.DashboardStats;
import com.bank.bms.entity.AccountStatus;
import com.bank.bms.entity.Role;
import com.bank.bms.entity.TransactionType;
import com.bank.bms.repository.AccountRepository;
import com.bank.bms.repository.CustomerRepository;
import com.bank.bms.repository.TransactionRepository;
import com.bank.bms.repository.UserRepository;
import com.bank.bms.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public DashboardServiceImpl(CustomerRepository customerRepository, AccountRepository accountRepository,
                                TransactionRepository transactionRepository, UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DashboardStats getStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(23, 59, 59);

        BigDecimal todayDeposits = transactionRepository.sumByTypeBetween(TransactionType.DEPOSIT, startOfDay, endOfDay);
        BigDecimal todayWithdrawals = transactionRepository.sumByTypeBetween(TransactionType.WITHDRAWAL, startOfDay, endOfDay);
        BigDecimal todayTransfers = transactionRepository.sumByTypeBetween(TransactionType.TRANSFER_OUT, startOfDay, endOfDay);

        List<String> months = new ArrayList<>();
        List<BigDecimal> monthlyDeposits = new ArrayList<>();
        List<BigDecimal> monthlyWithdrawals = new ArrayList<>();
        List<Long> monthlyTxCounts = new ArrayList<>();

        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            LocalDateTime start = ym.atDay(1).atStartOfDay();
            LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);
            months.add(ym.getMonth().name().substring(0, 3) + " " + ym.getYear());
            monthlyDeposits.add(transactionRepository.sumByTypeBetween(TransactionType.DEPOSIT, start, end));
            monthlyWithdrawals.add(transactionRepository.sumByTypeBetween(TransactionType.WITHDRAWAL, start, end));
            long count = transactionRepository.countByTypeBetween(TransactionType.DEPOSIT, start, end)
                    + transactionRepository.countByTypeBetween(TransactionType.WITHDRAWAL, start, end)
                    + transactionRepository.countByTypeBetween(TransactionType.TRANSFER_OUT, start, end);
            monthlyTxCounts.add(count);
        }

        return DashboardStats.builder()
                .totalCustomers(customerRepository.count())
                .totalAccounts(accountRepository.count())
                .activeAccounts(accountRepository.countByStatus(AccountStatus.ACTIVE))
                .frozenAccounts(accountRepository.countByStatus(AccountStatus.FROZEN))
                .totalTellers(userRepository.countByRole(Role.TELLER))
                .todayDeposits(todayDeposits)
                .todayWithdrawals(todayWithdrawals)
                .todayTransfers(todayTransfers)
                .months(months)
                .monthlyDeposits(monthlyDeposits)
                .monthlyWithdrawals(monthlyWithdrawals)
                .monthlyTransactionCounts(monthlyTxCounts)
                .build();
    }
}
