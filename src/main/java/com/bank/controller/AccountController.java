package com.bank.controller;

import com.bank.dto.AccountRequest;
import com.bank.dto.AccountResponse;
import com.bank.dto.AccountStatusRequest;
import com.bank.dto.AccountSummaryResponse;
import com.bank.service.AccountService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> openAccount(@Valid @RequestBody AccountRequest request) {
        AccountResponse created = accountService.openAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping("/customer/{id}")
    public ResponseEntity<List<AccountResponse>> getAccountsByCustomerId(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountsByCustomerId(id));
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<AccountSummaryResponse> getAccountSummary(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountSummaryById(id));
    }

    @GetMapping("/customer/{id}/summary")
    public ResponseEntity<List<AccountSummaryResponse>> getCustomerAccountSummaries(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountSummariesByCustomerId(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AccountResponse> updateAccountStatus(
            @PathVariable Long id,
            @Valid @RequestBody AccountStatusRequest request) {
        return ResponseEntity.ok(accountService.updateAccountStatus(id, request.getStatus()));
    }
}
