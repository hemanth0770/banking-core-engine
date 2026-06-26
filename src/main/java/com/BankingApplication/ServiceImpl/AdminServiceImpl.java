package com.BankingApplication.ServiceImpl;

import com.BankingApplication.dto.AdminTransactionResponse;
import com.BankingApplication.dto.AuditLogResponse;
import com.BankingApplication.dto.UserResponse;
import com.BankingApplication.entity.Transaction;
import com.BankingApplication.entity.User;
import com.BankingApplication.enums.UserStatus;
import com.BankingApplication.exceptions.UserNotFoundException;
import com.BankingApplication.mapper.AuditLogMapper;
import com.BankingApplication.mapper.TransactionMapper;
import com.BankingApplication.mapper.UserMapper;
import com.BankingApplication.repository.AuditLogRepository;
import com.BankingApplication.repository.TransactionRepository;
import com.BankingApplication.repository.UserRepository;
import com.BankingApplication.service.AdminService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    private final TransactionRepository transactionRepository;

    private final AuditLogRepository auditLogRepository;

    private final UserMapper userMapper;

    private final TransactionMapper transactionMapper;

    private final AuditLogMapper auditLogMapper;

    @Override
    @Transactional
    public Page<UserResponse> getUsers(int page, int size) {

            Pageable pageable =
                    PageRequest.of(
                            page,
                            size,
                            Sort.by("createdAt")
                                    .descending());

            return userRepository
                    .findAll(pageable)
                    .map(userMapper::toResponse);

    }

    @Override
    @Transactional
    public Page<AdminTransactionResponse> getTransactions(int page, int size) {
        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt")
                                .descending());

        return transactionRepository
                .findAllByOrderByCreatedAtDesc(
                        pageable)
                .map(this::mapTransaction);
    }

    @Override
    public Page<AuditLogResponse> getAuditLogs(int page, int size) {
        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt")
                                .descending());

        return auditLogRepository
                .findAllByOrderByCreatedAtDesc(
                        pageable)
                .map(auditLogMapper::toResponse);
    }

    @Override
    @Transactional
    public void suspendUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                                new UserNotFoundException(
                                        "User not found"));

        user.setStatus(
                UserStatus.SUSPENDED);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void activateUser(Long userId) {
        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "User not found"));

        user.setStatus(
                UserStatus.ACTIVE);

        userRepository.save(user);
    }

    private AdminTransactionResponse mapTransaction(Transaction transaction) {

        return new AdminTransactionResponse(
                transaction.getTransactionId(),

                transaction.getFromAccount() != null
                        ? transaction.getFromAccount()
                        .getAccountNumber()
                        : null,

                transaction.getToAccount() != null
                        ? transaction.getToAccount()
                        .getAccountNumber()
                        : null,

                transaction.getAmount(),

                transaction.getTransactionType()
                        .name(),

                transaction.getStatus()
                        .name(),

                transaction.getCreatedAt()
        );
    }
}
