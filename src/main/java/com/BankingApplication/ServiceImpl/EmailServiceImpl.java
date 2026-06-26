package com.BankingApplication.ServiceImpl;

import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.User;
import com.BankingApplication.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Async
    @Override
    public void sendAccountCreatedEmail(User user, BankAccount account) {
        sendEmail(
                user.getEmail(),
                "Bank Account Created",
                """
                Your bank account has been created.

                Account Number: %s
                Account Type: %s

                Thank you for banking with us.
                """.formatted(
                        account.getAccountNumber(),
                        account.getAccountType()
                )
        );
    }

    @Async
    @Override
    public void sendDepositEmail(User user, BankAccount account, BigDecimal amount) {
        sendEmail(
                user.getEmail(),
                "Deposit Successful",
                """
                Amount Deposited: %s

                Account Number: %s

                Current Balance: %s
                """.formatted(
                        amount,
                        account.getAccountNumber(),
                        account.getBalance()
                )
        );
    }

    @Async
    @Override
    public void sendWithdrawalEmail(User user, BankAccount account, BigDecimal amount) {
        sendEmail(
                user.getEmail(),
                "Withdrawal Successful",
                """
                Amount Withdrawn: %s

                Account Number: %s

                Current Balance: %s
                """.formatted(
                        amount,
                        account.getAccountNumber(),
                        account.getBalance()
                )
        );
    }

    @Async
    @Override
    public void sendTransferEmail(User user, BankAccount fromAccount, BankAccount toAccount, BigDecimal amount) {
        sendEmail(
                user.getEmail(),
                "Transfer Successful",
                """
                Amount: %s

                From: %s

                To: %s
                """.formatted(
                        amount,
                        fromAccount.getAccountNumber(),
                        toAccount.getAccountNumber()
                )
        );
    }

    @Async
    @Override
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
