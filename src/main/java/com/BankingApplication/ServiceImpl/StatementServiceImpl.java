package com.BankingApplication.ServiceImpl;

import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.Transaction;
import com.BankingApplication.entity.User;
import com.BankingApplication.exceptions.InvalidAccountException;
import com.BankingApplication.exceptions.UnauthorizedAccountAccessException;
import com.BankingApplication.exceptions.UserNotFoundException;
import com.BankingApplication.repository.BankAccountRepository;
import com.BankingApplication.repository.TransactionRepository;
import com.BankingApplication.repository.UserRepository;
import com.BankingApplication.service.StatementService;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StatementServiceImpl implements StatementService {

    private final UserRepository userRepository;

    private final BankAccountRepository bankAccountRepository;

    private final TransactionRepository transactionRepository;

    @Override
    public byte[] generateStatement(String email, String accountNumber) {
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found"));

        BankAccount account =
                bankAccountRepository
                        .findByAccountNumber(
                                accountNumber)
                        .orElseThrow(() ->
                                new InvalidAccountException(
                                        "Account not found"));

        verifyOwnership(user, account);

        List<Transaction> transactions =
                transactionRepository
                        .findByFromAccountOrToAccountOrderByCreatedAtDesc(
                                account,
                                account
                        );

        try (
                ByteArrayOutputStream out =
                        new ByteArrayOutputStream()
        ) {

            Document document = new Document();

            PdfWriter.getInstance(
                    document,
                    out
            );

            document.open();

            document.add(
                    new Paragraph(
                            "BANK ACCOUNT STATEMENT"
                    )
            );

            document.add(
                    new Paragraph(" ")
            );

            document.add(
                    new Paragraph(
                            "Customer : "
                                    + user.getFirstName()
                                    + " "
                                    + user.getLastName()
                    )
            );

            document.add(
                    new Paragraph(
                            "Account Number : "
                                    + account.getAccountNumber()
                    )
            );

            document.add(
                    new Paragraph(
                            "Account Type : "
                                    + account.getAccountType()
                    )
            );

            document.add(
                    new Paragraph(
                            "Current Balance : ₹"
                                    + account.getBalance()
                    )
            );

            document.add(
                    new Paragraph(" ")
            );

            PdfPTable table = new PdfPTable(5);

            table.setWidthPercentage(100);

            table.addCell("Date");

            table.addCell(
                    "Transaction ID"
            );

            table.addCell("Type");

            table.addCell("Amount");

            table.addCell("Status");

            for (Transaction transaction :
                    transactions) {

                table.addCell(
                        String.valueOf(
                                transaction
                                        .getCreatedAt()
                        )
                );

                table.addCell(
                        transaction
                                .getTransactionId()
                );

                table.addCell(
                        transaction
                                .getTransactionType()
                                .name()
                );

                table.addCell(
                        transaction
                                .getAmount()
                                .toString()
                );

                table.addCell(
                        transaction
                                .getStatus()
                                .name()
                );
            }

            document.add(table);

            document.close();

            return out.toByteArray();

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Failed to generate statement",
                    ex
            );
        }
    }

    private void verifyOwnership(
            User user,
            BankAccount account) {

        if (!account.getUser()
                .getId()
                .equals(user.getId())) {

            throw new UnauthorizedAccountAccessException(
                    "You do not own this account"
            );
        }
    }

}
