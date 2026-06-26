package com.BankingApplication.dto.transactionDtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank
        String fromAccountNumber,

        @NotBlank
        String toAccountNumber,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,

        String remarks
) {
}
