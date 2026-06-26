package com.BankingApplication.dto.transactionDtos;

import com.BankingApplication.enums.TransactionStatus;
import com.BankingApplication.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String transactionId,

        TransactionType transactionType,

        TransactionStatus status,

        BigDecimal amount,

        String fromAccount,

        String toAccount,

        String remarks,

        LocalDateTime createdAt
) {
}
