package com.BankingApplication.dto;

import com.BankingApplication.enums.UserRole;
import com.BankingApplication.enums.UserStatus;

public record UserResponse(
        Long id,

        String customerId,

        String firstName,

        String lastName,

        String email,

        UserRole role,

        UserStatus status
) {
}
