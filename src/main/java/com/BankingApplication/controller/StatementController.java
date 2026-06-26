package com.BankingApplication.controller;

import com.BankingApplication.service.StatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Statement APIs",
        description = "Operations related to PDF bank statements"
)
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class StatementController {

    private final StatementService statementService;


    @Operation(
            summary = "Download Account Statement",
            description = """
                Generates and downloads a PDF statement
                containing account information and
                transaction history for the specified account.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Statement generated successfully"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not own the account"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    @GetMapping("/{accountNumber}/statement")
    public ResponseEntity<byte[]>
    downloadStatement(
            Authentication authentication,
            @PathVariable String accountNumber) {

        byte[] pdf =
                statementService.generateStatement(
                        authentication.getName(),
                        accountNumber);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=statement.pdf")
                .contentType(
                        MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
