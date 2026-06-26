package com.BankingApplication.transaction;

import com.BankingApplication.ServiceImpl.TransactionServiceImpl;
import com.BankingApplication.databaseSequences.entity.TransactionSequence;
import com.BankingApplication.databaseSequences.repository.TransactionSequenceRepository;
import com.BankingApplication.dto.transactionDtos.DepositRequest;
import com.BankingApplication.dto.transactionDtos.TransferRequest;
import com.BankingApplication.dto.transactionDtos.WithdrawRequest;
import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.Transaction;
import com.BankingApplication.entity.User;
import com.BankingApplication.exceptions.InsufficientBalanceException;
import com.BankingApplication.exceptions.InvalidAccountException;
import com.BankingApplication.exceptions.UnauthorizedAccountAccessException;
import com.BankingApplication.repository.BankAccountRepository;
import com.BankingApplication.repository.TransactionRepository;
import com.BankingApplication.repository.UserRepository;
import com.BankingApplication.service.AuditService;
import com.BankingApplication.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionSequenceRepository transactionSequenceRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User user;

    private BankAccount account;

    private BankAccount destinationAccount;

    @BeforeEach
    void setUp() {

         user = User.builder()
                .id(1L)
                .email("test@gmail.com")
                .build();

         account = BankAccount.builder()
                .id(1L)
                .accountNumber("100000000001")
                .balance(BigDecimal.valueOf(1000))
                .user(user)
                .build();

         destinationAccount =
                BankAccount.builder()
                        .id(2L)
                        .accountNumber("100000000002")
                        .balance(BigDecimal.valueOf(500))
                        .user(user)
                        .build();
    }


    @Test
    void shouldDepositSuccessfully() {
        User user = User.builder()
                .id(1L)
                .email("test@gmail.com")
                .build();

        BankAccount account =
                BankAccount.builder()
                        .accountNumber("100000000001")
                        .balance(
                                BigDecimal.valueOf(100))
                        .user(user)
                        .build();

        TransactionSequence sequence = new TransactionSequence();
        sequence.setId(1L);

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        when(bankAccountRepository.findByAccountNumber(account.getAccountNumber()))
                .thenReturn(Optional.of(account));

        when(transactionSequenceRepository.save(any()))
                .thenReturn(sequence);

        when(bankAccountRepository.save(any(
                BankAccount.class)))
                .thenAnswer(
                        invocation -> invocation.getArgument(0));

        when(transactionRepository.save(any(
                Transaction.class)))
                .thenAnswer(
                        invocation -> invocation.getArgument(0));


        transactionService.deposit(
                user.getEmail(),
                new DepositRequest(
                        account.getAccountNumber(),
                        BigDecimal.valueOf(50),
                        "Cash Deposit"
                )
        );

        assertEquals(
                BigDecimal.valueOf(150),
                account.getBalance()
        );

        verify(bankAccountRepository)
                .save(account);

        verify(transactionRepository)
                .save(any(Transaction.class));
    }

    @Test
    void shouldWithdrawSuccessfully() {

        WithdrawRequest request =
                new WithdrawRequest(
                        "100000000001",
                        BigDecimal.valueOf(200),
                        "ATM Withdrawal"
                );

        TransactionSequence sequence =
                new TransactionSequence();
        sequence.setId(1L);

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository.findByAccountNumber(
                account.getAccountNumber()))
                .thenReturn(Optional.of(account));

        when(bankAccountRepository.save(any(
                BankAccount.class)))
                .thenAnswer(
                        invocation -> invocation.getArgument(0));

        when(transactionSequenceRepository.save(any()))
                .thenReturn(sequence);

        when(transactionRepository.save(any(
                Transaction.class)))
                .thenAnswer(
                        invocation -> invocation.getArgument(0));

        transactionService.withdraw(
                user.getEmail(),
                request);

        assertEquals(
                BigDecimal.valueOf(800),
                account.getBalance());

        verify(bankAccountRepository)
                .save(account);

        verify(transactionRepository)
                .save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenBalanceIsLow() {

        WithdrawRequest request =
                new WithdrawRequest(
                        "100000000001",
                        BigDecimal.valueOf(2000),
                        "ATM Withdrawal"
                );

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByAccountNumber(
                        account.getAccountNumber()))
                .thenReturn(Optional.of(account));

        assertThrows(
                InsufficientBalanceException.class,
                () -> transactionService.withdraw(
                        user.getEmail(),
                        request)
        );
    }

    @Test
    void shouldTransferSuccessfully() {

        TransferRequest request =
                new TransferRequest(
                        "100000000001",
                        "100000000002",
                        BigDecimal.valueOf(300),
                        "Transfer"
                );

        TransactionSequence sequence = new TransactionSequence();
        sequence.setId(1L);

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByAccountNumber(
                        "100000000001"))
                .thenReturn(Optional.of(account));

        when(bankAccountRepository
                .findByAccountNumber(
                        "100000000002"))
                .thenReturn(Optional.of(destinationAccount));

        when(transactionSequenceRepository.save(any()))
                .thenReturn(sequence);

        when(transactionRepository.save(any(
                Transaction.class)))
                .thenAnswer(
                        invocation -> invocation.getArgument(0)
                );

        transactionService.transfer(
                user.getEmail(),
                request);

        assertEquals(
                BigDecimal.valueOf(700),
                account.getBalance());

        assertEquals(
                BigDecimal.valueOf(800),
                destinationAccount.getBalance());


    }

    @Test
    void shouldRejectSameAccountTransfer() {

        TransferRequest request =
                new TransferRequest(
                        "100000000001",
                        "100000000001",
                        BigDecimal.valueOf(100),
                        "Transfer"
                );

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByAccountNumber(
                        "100000000001"))
                .thenReturn(Optional.of(account));

        assertThrows(
                InvalidAccountException.class,
                () -> transactionService.transfer(
                        user.getEmail(),
                        request)
        );
    }

    @Test
    void shouldRejectOtherUsersAccount() {

        User anotherUser =
                User.builder()
                        .id(99L)
                        .email("other@gmail.com")
                        .build();

        BankAccount otherAccount =
                BankAccount.builder()
                        .accountNumber("100000000002")
                        .balance(BigDecimal.valueOf(1000))
                        .user(anotherUser)
                        .build();

        WithdrawRequest request =
                new WithdrawRequest(
                        "100000000002",
                        BigDecimal.valueOf(100),
                        "Withdraw"
                );

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByAccountNumber(
                        "100000000002"))
                .thenReturn(Optional.of(otherAccount));

        assertThrows(
                UnauthorizedAccountAccessException.class,
                () -> transactionService.withdraw(
                        user.getEmail(),
                        request)
        );
    }
}
