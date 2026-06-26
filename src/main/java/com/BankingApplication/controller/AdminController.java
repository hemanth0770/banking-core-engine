package com.BankingApplication.controller;

import com.BankingApplication.dto.AdminTransactionResponse;
import com.BankingApplication.dto.AuditLogResponse;
import com.BankingApplication.dto.UserResponse;
import com.BankingApplication.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Admin APIs",
        description = "Administrative operations"
)
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    @Operation(
            summary = "Get All Users",
            description = "Returns paginated list of all users"
    )
    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getUsers(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(adminService.getUsers(page, size));
    }


    @Operation(
            summary = "Get All Transactions",
            description = "Returns a paginated list of all transactions in the system"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transactions retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied. Admin role required"
            )
    })
    @GetMapping("/transactions")
    public ResponseEntity<Page<AdminTransactionResponse>> getTransactions(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                adminService.getTransactions(
                        page,
                        size));
    }


    @Operation(
            summary = "Get Audit Logs",
            description = "Returns a paginated list of audit log entries"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Audit logs retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied. Admin role required"
            )
    })
    @GetMapping("/audit-logs")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                adminService.getAuditLogs(
                        page,
                        size));
    }


    @Operation(
            summary = "Suspend User",
            description = "Suspends a user account and prevents further operations"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User suspended successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied. Admin role required"
            )
    })
    @PutMapping("/users/{id}/suspend")
    public ResponseEntity<String> suspendUser(
            @PathVariable Long id) {

        adminService.suspendUser(id);

        return ResponseEntity.ok(
                "User suspended");
    }


    @Operation(
            summary = "Activate User",
            description = "Reactivates a suspended user account"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User activated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied. Admin role required"
            )
    })
    @PutMapping("/users/{id}/activate")
    public ResponseEntity<String> activateUser(
            @PathVariable Long id) {

        adminService.activateUser(id);

        return ResponseEntity.ok(
                "User activated");
    }
}
