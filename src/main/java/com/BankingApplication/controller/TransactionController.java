package com.BankingApplication.controller;

import com.BankingApplication.dto.transactionDtos.DepositRequest;
import com.BankingApplication.dto.transactionDtos.TransactionResponse;
import com.BankingApplication.dto.transactionDtos.TransferRequest;
import com.BankingApplication.dto.transactionDtos.WithdrawRequest;
import com.BankingApplication.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(
            summary = "Deposit Money",
            description = "Deposits money into a bank account"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Deposit successful"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Account does not belong to user"
            )
    })
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            Authentication authentication,
            @Valid @RequestBody DepositRequest request) {

        return ResponseEntity.ok(
                transactionService.deposit(
                        authentication.getName(),
                        request
                )
        );
    }


        @Operation(
            summary = "Withdraw Money",
            description = "Withdraws money from a bank account"
        )
        @PostMapping("/withdraw")
        public ResponseEntity<TransactionResponse> withdraw(
                Authentication authentication,
                @Valid @RequestBody WithdrawRequest request) {

            return ResponseEntity.ok(
                    transactionService.withdraw(
                            authentication.getName(),
                            request
                    )
            );
        }

    @Operation(
            summary = "Transfer Funds",
            description = "Transfers money from one account to another"
    )
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request) {

        return ResponseEntity.ok(
                transactionService.transfer(
                        authentication.getName(),
                        request
                )
        );
    }

    @Operation(
            summary = "View Transaction History",
            description = "Returns all transactions for the authenticated user"
    )
        @GetMapping
        public ResponseEntity<Page<TransactionResponse>>
        getAllTransactions(
                Authentication authentication,

                @RequestParam(defaultValue = "0")
                int page,

                @RequestParam(defaultValue = "10")
                int size) {

            return ResponseEntity.ok(
                    transactionService.getAllTransactions(
                            authentication.getName(),
                            page,
                            size
                    )
            );
        }


    @Operation(
            summary = "View Account Transactions",
            description = "Returns transactions for a specific account"
    )
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<Page<TransactionResponse>> getAccountTransactions(
            Authentication authentication,

            @PathVariable String accountNumber,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                transactionService.getAccountTransactions(
                        authentication.getName(),
                        accountNumber,
                        page,
                        size
                )
        );
    }

}
