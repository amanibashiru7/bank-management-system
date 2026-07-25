package com.bank.bms.service;

import com.bank.bms.entity.Transaction;
import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    List<Transaction> dailyReport(LocalDate date);
    List<Transaction> monthlyReport(int year, int month);
    byte[] exportTransactionsPdf(List<Transaction> transactions, String title);
    byte[] exportTransactionsExcel(List<Transaction> transactions, String title);
}
