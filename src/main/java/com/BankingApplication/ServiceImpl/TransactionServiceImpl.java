package com.BankingApplication.ServiceImpl;

import com.BankingApplication.databaseSequences.entity.TransactionSequence;
import com.BankingApplication.databaseSequences.repository.TransactionSequenceRepository;
import com.BankingApplication.dto.transactionDtos.DepositRequest;
import com.BankingApplication.dto.transactionDtos.TransactionResponse;
import com.BankingApplication.dto.transactionDtos.TransferRequest;
import com.BankingApplication.dto.transactionDtos.WithdrawRequest;
import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.Transaction;
import com.BankingApplication.entity.User;
import com.BankingApplication.enums.AuditAction;
import com.BankingApplication.enums.TransactionStatus;
import com.BankingApplication.enums.TransactionType;
import com.BankingApplication.exceptions.InsufficientBalanceException;
import com.BankingApplication.exceptions.InvalidAccountException;
import com.BankingApplication.exceptions.UnauthorizedAccountAccessException;
import com.BankingApplication.exceptions.UserNotFoundException;
import com.BankingApplication.repository.BankAccountRepository;
import com.BankingApplication.repository.TransactionRepository;
import com.BankingApplication.repository.UserRepository;
import com.BankingApplication.service.AuditService;
import com.BankingApplication.service.EmailService;
import com.BankingApplication.service.TransactionService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final UserRepository userRepository;

    private final BankAccountRepository bankAccountRepository;

    private final TransactionRepository transactionRepository;

    private final TransactionSequenceRepository
            transactionSequenceRepository;

    private final AuditService auditService;

    private final EmailService emailService;

    private User getUser(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found"));
    }

    private BankAccount getAccount(
            String accountNumber) {

        return bankAccountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new InvalidAccountException(
                                "Account not found"));
    }

    private void verifyOwnership(User user, BankAccount account) {

        if (!account.getUser()
                .getId()
                .equals(user.getId())) {

            throw new UnauthorizedAccountAccessException(
                    "Account does not belong to user");
        }
    }

    private String generateTransactionId() {

        TransactionSequence sequence =
                transactionSequenceRepository.save(
                        new TransactionSequence());

        return "TXN"
                + LocalDate.now()
                .format(
                        DateTimeFormatter
                                .BASIC_ISO_DATE)
                + String.format(
                "%06d",
                sequence.getId());
    }

    @Transactional
    @Override
    @CacheEvict(
            value = "accounts",
            key = "#request.accountNumber()"
    )
    public TransactionResponse deposit(String email, DepositRequest request) {
        User user = getUser(email);

        BankAccount account = getAccount(request.accountNumber());

        verifyOwnership(user, account);

        account.setBalance(
                account.getBalance()
                        .add(request.amount()));

        bankAccountRepository.save(account);

        Transaction transaction =
                Transaction.builder()
                        .transactionId(
                                generateTransactionId())
                        .transactionType(
                                TransactionType.DEPOSIT)
                        .status(
                                TransactionStatus.SUCCESS)
                        .amount(
                                request.amount())
                        .remarks(
                                request.remarks() == null || request.remarks().isBlank()
                                        ? "Cash Deposit"
                                        : request.remarks())
                        .toAccount(account)
                        .build();

        transaction = transactionRepository.save(transaction);

        auditService.log(
                email,
                AuditAction.DEPOSIT,
                "Deposited "
                        + request.amount()
                        + " into account "
                        + account.getAccountNumber()
        );

        emailService.sendDepositEmail(
                user,
                account,
                request.amount()
        );

        return mapToResponse(transaction);
    }


    @Override
    @Transactional
    @CacheEvict(
            value = "accounts",
            key = "#request.accountNumber()"
    )
    public TransactionResponse withdraw(String email, WithdrawRequest request) {
        User user = getUser(email);

        BankAccount account =
                getAccount(request.accountNumber());

        verifyOwnership(user, account);

        if (account.getBalance()
                .compareTo(request.amount()) < 0) {

            throw new InsufficientBalanceException(
                    "Insufficient balance");
        }

        account.setBalance(
                account.getBalance()
                        .subtract(request.amount()));

        bankAccountRepository.save(account);

        Transaction transaction =
                Transaction.builder()
                        .transactionId(
                                generateTransactionId())
                        .transactionType(
                                TransactionType.WITHDRAW)
                        .status(
                                TransactionStatus.SUCCESS)
                        .amount(
                                request.amount())
                        .remarks(
                                request.remarks())
                        .fromAccount(account)
                        .build();

        transaction =
                transactionRepository.save(transaction);

        auditService.log(
                email,
                AuditAction.WITHDRAW,
                "Withdrawn "
                        + request.amount()
                        + " from account "
                        + account.getAccountNumber()
        );

        emailService.sendWithdrawalEmail(
                user,
                account,
                request.amount()
        );

        return mapToResponse(transaction);
    }


    @Override
    @Transactional
    @Caching(
            evict = {

                    @CacheEvict(
                            value = "accounts",
                            key =
                                    "#request.fromAccountNumber()"),

                    @CacheEvict(
                            value = "accounts",
                            key =
                                    "#request.toAccountNumber()")
            }
    )
    public TransactionResponse transfer(String email, TransferRequest request) {

        User user = getUser(email);

        BankAccount fromAccount = getAccount(request.fromAccountNumber());

        verifyOwnership(user, fromAccount);

        BankAccount toAccount = getAccount(request.toAccountNumber());

        if (fromAccount.getAccountNumber().equals(toAccount.getAccountNumber())) {

            throw new InvalidAccountException("Cannot transfer to same account");

        }

        if (fromAccount.getBalance().compareTo(request.amount()) < 0) {

            throw new InsufficientBalanceException(
                    "Insufficient balance");
        }

        fromAccount.setBalance(
                fromAccount.getBalance()
                        .subtract(request.amount()));

        toAccount.setBalance(
                toAccount.getBalance()
                        .add(request.amount()));

        bankAccountRepository.save(fromAccount);
        bankAccountRepository.save(toAccount);

        Transaction transaction =
                Transaction.builder()
                        .transactionId(
                                generateTransactionId())
                        .transactionType(
                                TransactionType.TRANSFER)
                        .status(
                                TransactionStatus.SUCCESS)
                        .amount(
                                request.amount())
                        .remarks(
                                request.remarks())
                        .fromAccount(fromAccount)
                        .toAccount(toAccount)
                        .build();

        transaction =
                transactionRepository.save(transaction);

        auditService.log(
                email,
                AuditAction.TRANSFER,
                "Transferred "
                        + request.amount()
                        + " from "
                        + fromAccount.getAccountNumber()
                        + " to "
                        + toAccount.getAccountNumber()
        );

        emailService.sendTransferEmail(
                user,
                fromAccount,
                toAccount,
                request.amount()
        );

        return mapToResponse(transaction);
    }



    @Override
    public Page<TransactionResponse> getAllTransactions(String email, int page, int size) {

        User user = getUser(email);

        Pageable pageable = PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt")
                                .descending());

        auditService.log(
                email,
                AuditAction.VIEW_TRANSACTIONS,
                "Viewed all transactions"
        );

        return transactionRepository
                .findAllUserTransactions(user, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<TransactionResponse> getAccountTransactions(String email, String accountNumber, int page, int size) {
        User user = getUser(email);

        BankAccount account =
                bankAccountRepository
                        .findByAccountNumber(
                                accountNumber)
                        .orElseThrow(() ->
                                new InvalidAccountException(
                                        "Account not found"));

        verifyOwnership(user, account);

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt")
                                .descending());

        auditService.log(
                email,
                AuditAction.VIEW_ACCOUNT_STATEMENT,
                "Viewed statement for account "
                        + accountNumber
        );

        return transactionRepository
                .findAccountTransactions(
                        account,
                        pageable)
                .map(this::mapToResponse);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {

        return new TransactionResponse(
                transaction.getTransactionId(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getAmount(),
                transaction.getFromAccount() != null
                        ? transaction.getFromAccount()
                        .getAccountNumber()
                        : null,
                transaction.getToAccount() != null
                        ? transaction.getToAccount()
                        .getAccountNumber()
                        : null,
                transaction.getRemarks(),
                transaction.getCreatedAt()
        );
    }
}