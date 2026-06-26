package com.BankingApplication.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminTransactionResponse(
        String transactionId,

        String fromAccount,

        String toAccount,

        BigDecimal amount,

        String transactionType,

        String status,

        LocalDateTime createdAt
) {
}
