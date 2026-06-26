package com.BankingApplication.service;

import com.BankingApplication.dto.AccountResponse;
import com.BankingApplication.dto.CreateAccountRequest;

import java.util.List;

public interface AccountService {
    AccountResponse createAccount(String email, CreateAccountRequest request);

    List<AccountResponse> getMyAccounts(String email);

    AccountResponse getAccount(String email, String accountNumber);
}
