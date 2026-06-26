package com.BankingApplication.dto;

import com.BankingApplication.enums.AccountStatus;
import com.BankingApplication.enums.AccountType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponse {
    private String accountNumber;

    private AccountType accountType;

    private AccountStatus status;

    private BigDecimal balance;

    private LocalDateTime openedAt;
}
