package com.bank.bms.repository;

import com.bank.bms.entity.Transaction;
import com.bank.bms.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountNumberOrderByCreatedAtDesc(String accountNumber);

    List<Transaction> findTop10ByOrderByCreatedAtDesc();

    Page<Transaction> findByAccountNumberOrderByCreatedAtDesc(String accountNumber, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE " +
            "t.referenceNumber LIKE CONCAT('%', :q, '%') OR " +
            "t.accountNumber LIKE CONCAT('%', :q, '%')")
    Page<Transaction> search(@Param("q") String q, Pageable pageable);

    @Query("SELECT COALESCE(SUM(t.amount),0) FROM Transaction t WHERE t.type = :type AND t.createdAt BETWEEN :start AND :end")
    BigDecimal sumByTypeBetween(@Param("type") TransactionType type,
                                @Param("start") LocalDateTime start,
                                @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.type = :type AND t.createdAt BETWEEN :start AND :end")
    long countByTypeBetween(@Param("type") TransactionType type,
                            @Param("start") LocalDateTime start,
                            @Param("end") LocalDateTime end);

    List<Transaction> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
}
