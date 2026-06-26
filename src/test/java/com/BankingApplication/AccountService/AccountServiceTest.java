package com.BankingApplication.AccountService;

import com.BankingApplication.ServiceImpl.AccountServiceImpl;
import com.BankingApplication.databaseSequences.entity.AccountSequence;
import com.BankingApplication.databaseSequences.repository.AccountSequenceRepository;
import com.BankingApplication.dto.AccountResponse;
import com.BankingApplication.dto.CreateAccountRequest;
import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.User;
import com.BankingApplication.enums.AccountStatus;
import com.BankingApplication.enums.AccountType;
import com.BankingApplication.exceptions.InvalidAccountException;
import com.BankingApplication.exceptions.UnauthorizedAccountAccessException;
import com.BankingApplication.exceptions.UserNotFoundException;
import com.BankingApplication.repository.BankAccountRepository;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private AccountSequenceRepository accountSequenceRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AccountServiceImpl accountService;

    private User user;

    @BeforeEach
    void setUp() {

        user = User.builder()
                .id(1L)
                .email("test@gmail.com")
                .build();
    }

    @Test
    void shouldCreateSavingsAccountSuccessfully() {
        CreateAccountRequest request =
                new CreateAccountRequest(
                        AccountType.SAVINGS
                );

        AccountSequence sequence = new AccountSequence();

        sequence.setId(1L);

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(accountSequenceRepository.save(any()))
                .thenReturn(sequence);

        when(bankAccountRepository.save(any()))
                .thenAnswer(
                        invocation ->
                                invocation.getArgument(0)
                );

        AccountResponse response =
                accountService.createAccount(
                        user.getEmail(),
                        request
                );

        assertEquals(
                AccountType.SAVINGS,
                response.getAccountType());

        assertEquals(
                AccountStatus.ACTIVE,
                response.getStatus());

        assertEquals(
                BigDecimal.ZERO,
                response.getBalance());

        verify(bankAccountRepository)
                .save(any(BankAccount.class));
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findByEmail(
                "missing@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> accountService.createAccount(
                        "missing@gmail.com",
                        new CreateAccountRequest(
                                AccountType.SAVINGS)
                )
        );
    }

    @Test
    void shouldGetMyAccountsSuccessfully(){
        BankAccount account1 =
                BankAccount.builder()
                        .accountNumber(
                                "100000000001")
                        .accountType(
                                AccountType.SAVINGS)
                        .status(
                                AccountStatus.ACTIVE)
                        .balance(
                                BigDecimal.valueOf(1000))
                        .user(user)
                        .build();

        BankAccount account2 =
                BankAccount.builder()
                        .accountNumber(
                                "100000000002")
                        .accountType(
                                AccountType.CURRENT)
                        .status(
                                AccountStatus.ACTIVE)
                        .balance(
                                BigDecimal.valueOf(2000))
                        .user(user)
                        .build();

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByUser(user))
                .thenReturn(
                        List.of(
                                account1,
                                account2
                        ));

        List<AccountResponse> result =
                accountService.getMyAccounts(
                        user.getEmail());

        assertEquals(
                2,
                result.size());
    }

    @Test
    void shouldRejectAccessToOtherUsersAccount(){

        User anotherUser =
                User.builder()
                        .id(99L)
                        .email("other@gmail.com")
                        .build();

        BankAccount otherAccount =
                BankAccount.builder()
                        .accountNumber(
                                "100000000002")
                        .user(anotherUser)
                        .build();

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByAccountNumber(
                        "100000000002"))
                .thenReturn(
                        Optional.of(otherAccount)
                );

        assertThrows(
                UnauthorizedAccountAccessException.class,
                () -> accountService.getAccount(
                        user.getEmail(),
                        "100000000002")
        );
    }

    @Test // Get Account based on ACC No
    void shouldGetAccountSuccessfully() {

        BankAccount account =
                BankAccount.builder()
                        .accountNumber(
                                "100000000001")
                        .accountType(
                                AccountType.SAVINGS)
                        .status(
                                AccountStatus.ACTIVE)
                        .balance(
                                BigDecimal.valueOf(1000))
                        .user(user)
                        .build();

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByAccountNumber(
                        account.getAccountNumber()))
                .thenReturn(Optional.of(account));

        AccountResponse response =
                accountService.getAccount(
                        user.getEmail(),
                        account.getAccountNumber()
                );

        assertNotNull(response);

        assertEquals(
                account.getAccountNumber(),
                response.getAccountNumber()
        );

        assertEquals(
                account.getBalance(),
                response.getBalance()
        );
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {

        BankAccount account =
                BankAccount.builder()
                        .accountNumber(
                                "100000000001")
                        .accountType(
                                AccountType.SAVINGS)
                        .status(
                                AccountStatus.ACTIVE)
                        .balance(
                                BigDecimal.valueOf(1000))
                        .user(user)
                        .build();

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository
                .findByAccountNumber(
                        account.getAccountNumber()))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidAccountException.class,
                () -> accountService.getAccount(
                        user.getEmail(),
                        account.getAccountNumber()
                )
        );
    }



}
