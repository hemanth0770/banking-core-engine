package com.BankingApplication.dto;

import java.time.LocalDateTime;

public record AuditLogResponse(
        String auditId,

        String userEmail,

        String action,

        String details,

        LocalDateTime createdAt
) {
}
