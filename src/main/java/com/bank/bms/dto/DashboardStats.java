package com.bank.bms.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStats {
    private long totalCustomers;
    private long totalAccounts;
    private long activeAccounts;
    private long frozenAccounts;
    private long totalTellers;
    private BigDecimal todayDeposits;
    private BigDecimal todayWithdrawals;
    private BigDecimal todayTransfers;
    private List<String> months;
    private List<BigDecimal> monthlyDeposits;
    private List<BigDecimal> monthlyWithdrawals;
    private List<Long> monthlyTransactionCounts;
}
