package com.bank.bms.repository;

import com.bank.bms.entity.Account;
import com.bank.bms.entity.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    long countByStatus(AccountStatus status);

    List<Account> findByCustomerId(Long customerId);

    long countByCustomerIdAndStatusNot(Long customerId, AccountStatus status);

    @Query("SELECT a FROM Account a WHERE " +
            "a.accountNumber LIKE CONCAT('%', :q, '%') OR " +
            "LOWER(a.customer.firstName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(a.customer.lastName) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Account> search(@Param("q") String q, Pageable pageable);
}
