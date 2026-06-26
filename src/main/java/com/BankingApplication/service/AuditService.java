package com.BankingApplication.service;

import com.BankingApplication.enums.AuditAction;

public interface AuditService {
    void log(
            String userEmail,
            AuditAction action,
            String details
    );
}
