package com.BankingApplication.dto.transactionDtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record WithdrawRequest(
        @NotBlank
        String accountNumber,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,

        String remarks
) {
}
