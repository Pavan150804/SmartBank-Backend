package com.smartbank.controller;

import com.smartbank.dto.*;
import com.smartbank.service.AccountService;
import com.smartbank.service.TransactionService;
import com.smartbank.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
public class CustomerController {

    private final UserService userService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public CustomerController(
            UserService userService,
            AccountService accountService,
            TransactionService transactionService) {
        this.userService = userService;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserDto>> getProfile(Principal principal) {
        UserDto userDto = userService.getUserProfile(principal.getName());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", userDto));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(
            Principal principal,
            @Valid @RequestBody UserUpdateRequest request) {
        UserDto updated = userService.updateUserProfile(principal.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }

    @GetMapping("/account")
    public ResponseEntity<ApiResponse<AccountDto>> getAccountDetails(Principal principal) {
        AccountDto accountDto = accountService.getAccountByEmail(principal.getName());
        return ResponseEntity.ok(ApiResponse.success("Account details retrieved successfully", accountDto));
    }

    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalance(Principal principal) {
        BigDecimal balance = accountService.getBalanceByEmail(principal.getName());
        return ResponseEntity.ok(ApiResponse.success("Account balance retrieved successfully", balance));
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionDto>> deposit(
            Principal principal,
            @Valid @RequestBody DepositRequest request) {
        TransactionDto transaction = transactionService.deposit(principal.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Deposit completed successfully", transaction));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionDto>> withdraw(
            Principal principal,
            @Valid @RequestBody WithdrawRequest request) {
        TransactionDto transaction = transactionService.withdraw(principal.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Withdrawal completed successfully", transaction));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionDto>> transfer(
            Principal principal,
            @Valid @RequestBody TransferRequest request) {
        TransactionDto transaction = transactionService.transfer(principal.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Transfer completed successfully", transaction));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<TransactionDto>>> getTransactions(Principal principal) {
        List<TransactionDto> transactions = transactionService.getCustomerTransactions(principal.getName());
        return ResponseEntity.ok(ApiResponse.success("Transaction history retrieved successfully", transactions));
    }
}
