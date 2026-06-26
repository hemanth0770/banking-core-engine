package com.BankingApplication.service;

import com.BankingApplication.dto.transactionDtos.DepositRequest;
import com.BankingApplication.dto.transactionDtos.TransactionResponse;
import com.BankingApplication.dto.transactionDtos.TransferRequest;
import com.BankingApplication.dto.transactionDtos.WithdrawRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TransactionService {
    TransactionResponse deposit(
            String email,
            DepositRequest request);

    TransactionResponse withdraw(
            String email,
            WithdrawRequest request);

    TransactionResponse transfer(
            String email,
            TransferRequest request);


    Page<TransactionResponse> getAllTransactions(
            String email,
            int page,
            int size
    );

    Page<TransactionResponse> getAccountTransactions(
            String email,
            String accountNumber,
            int page,
            int size
    );
}
