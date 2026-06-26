package com.BankingApplication.ServiceImpl;

import com.BankingApplication.dto.AccountResponse;
import com.BankingApplication.dto.CreateAccountRequest;
import com.BankingApplication.databaseSequences.entity.AccountSequence;
import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.User;
import com.BankingApplication.enums.AccountStatus;
import com.BankingApplication.databaseSequences.repository.AccountSequenceRepository;
import com.BankingApplication.enums.AuditAction;
import com.BankingApplication.exceptions.InvalidAccountException;
import com.BankingApplication.exceptions.UnauthorizedAccountAccessException;
import com.BankingApplication.exceptions.UserNotFoundException;
import com.BankingApplication.repository.BankAccountRepository;
import com.BankingApplication.repository.UserRepository;
import com.BankingApplication.service.AccountService;
import com.BankingApplication.service.AuditService;
import com.BankingApplication.service.EmailService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final BankAccountRepository bankAccountRepository;

    private final UserRepository userRepository;

    private final AccountSequenceRepository accountSequenceRepository;

    private final AuditService auditService;

    private final EmailService emailService;


    @Override
    public AccountResponse createAccount(String email, CreateAccountRequest request) {

        User user = userRepository.findByEmail(email).orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        BankAccount account = BankAccount.builder().
                accountNumber(generateAccountNumber()).
                accountType(request.getAccountType()).
                status(AccountStatus.ACTIVE).
                balance(BigDecimal.ZERO).
                user(user).
                build();

        account = bankAccountRepository.save(account);

        auditService.log(
                email,
                AuditAction.ACCOUNT_CREATED,
                "Created account "
                        + account.getAccountNumber()
        );

        emailService.sendAccountCreatedEmail(
                user,
                account
        );

        return mapToResponse(account);
    }

    @Override
    public List<AccountResponse> getMyAccounts(String email) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        return bankAccountRepository
                .findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Cacheable(
            value = "accounts",
            key = "#accountNumber"
    )
    public AccountResponse getAccount(String email, String accountNumber) {
        User user = getUser(email);

        BankAccount account = getAccountByNumber(accountNumber);

        verifyOwnership(user, account);

        return mapToResponse(account);
    }

    // Helper
    private BankAccount getAccountByNumber(
            String accountNumber) {

        return bankAccountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new InvalidAccountException(
                                "Account not found"));
    }

    private User getUser(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found"));
    }

    private void verifyOwnership(User user, BankAccount account) {

        if (!account.getUser()
                .getId()
                .equals(user.getId())) {

            throw new UnauthorizedAccountAccessException(
                    "Account does not belong to user");
        }
    }

    private String generateAccountNumber() {

        AccountSequence sequence = accountSequenceRepository.save(new AccountSequence());

        return String.format(
                "100%09d",
                sequence.getId()
        );
    }

    private AccountResponse mapToResponse(BankAccount account) {

        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountType(),
                account.getStatus(),
                account.getBalance(),
                account.getOpenedAt()
        );
    }
}
