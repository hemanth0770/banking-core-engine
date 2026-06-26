package com.BankingApplication.service;

import com.BankingApplication.dto.AuthResponse;
import com.BankingApplication.dto.LoginRequest;
import com.BankingApplication.dto.RefreshTokenRequest;
import com.BankingApplication.dto.RegisterRequest;

public interface AuthService {

    void register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(
            RefreshTokenRequest request);

    void logout(String email);
}
