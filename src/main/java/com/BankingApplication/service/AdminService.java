package com.BankingApplication.service;

import com.BankingApplication.dto.AdminTransactionResponse;
import com.BankingApplication.dto.AuditLogResponse;
import com.BankingApplication.dto.UserResponse;
import org.springframework.data.domain.Page;

public interface AdminService {
    Page<UserResponse> getUsers(
            int page,
            int size);

    Page<AdminTransactionResponse>
    getTransactions(
            int page,
            int size);

    Page<AuditLogResponse>
    getAuditLogs(
            int page,
            int size);

    void suspendUser(Long userId);

    void activateUser(Long userId);
}
