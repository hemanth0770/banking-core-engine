package com.BankingApplication.controller;

import com.BankingApplication.dto.AccountResponse;
import com.BankingApplication.dto.CreateAccountRequest;
import com.BankingApplication.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(
            summary = "Create Bank Account",
            description = "Creates a new bank account for the authenticated user"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Account created successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(Authentication authentication, @Valid @RequestBody CreateAccountRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        accountService.createAccount(
                                authentication.getName(),
                                request
                        )
                );
    }

    @Operation(
            summary = "Get My Accounts",
            description = "Returns all accounts belonging to the authenticated user"
    )
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getMyAccounts(Authentication authentication) {

        return ResponseEntity.ok(
                accountService.getMyAccounts(authentication.getName())
        );
    }

    @Operation(
            summary = "Get Account Details",
            description = "Returns details of a specific account owned by the authenticated user"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Account details retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not own the requested account"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(Authentication authentication, @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                accountService.getAccount(
                        authentication.getName(),
                        accountNumber
                )
        );
    }
}
