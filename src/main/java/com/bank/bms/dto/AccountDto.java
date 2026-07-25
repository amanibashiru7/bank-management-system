package com.bank.bms.dto;

import com.bank.bms.entity.AccountStatus;
import com.bank.bms.entity.AccountType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDto {

    private Long id;
    private String accountNumber;

    @NotNull(message = "Customer is required")
    private Long customerId;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @DecimalMin(value = "0.0", message = "Opening balance cannot be negative")
    private BigDecimal openingBalance = BigDecimal.ZERO;

    private BigDecimal balance;
    private AccountStatus status;
    private String customerName;
}
