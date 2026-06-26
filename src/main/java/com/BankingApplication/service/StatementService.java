package com.BankingApplication.service;

public interface StatementService {

    byte[] generateStatement(
            String email,
            String accountNumber
    );

}
