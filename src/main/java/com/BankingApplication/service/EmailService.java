package com.BankingApplication.service;

import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.User;

import java.math.BigDecimal;

public interface EmailService {
    void sendAccountCreatedEmail(
            User user,
            BankAccount account
    );

    void sendDepositEmail(
            User user,
            BankAccount account,
            BigDecimal amount
    );

    void sendWithdrawalEmail(
            User user,
            BankAccount account,
            BigDecimal amount
    );

    void sendTransferEmail(
            User user,
            BankAccount fromAccount,
            BankAccount toAccount,
            BigDecimal amount
    );

    void sendEmail(
            String to,
            String subject,
            String body
    );
}
