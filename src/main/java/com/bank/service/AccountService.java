package com.bank.service;

import com.bank.dto.AccountRequest;
import com.bank.dto.AccountResponse;
import com.bank.dto.AccountSummaryResponse;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.repository.AccountRepository;
import com.bank.repository.CustomerRepository;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    public AccountResponse openAccount(AccountRequest request) {
        customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Customer not found with id: " + request.getCustomerId()));

        Account account = new Account();
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setCustomerId(request.getCustomerId());
        account.setAccountType("SAVINGS");
        account.setBalance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO);
        account.setStatus("ACTIVE");

        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    public AccountResponse getAccountById(Long accountId) {
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
        return AccountResponse.from(account);
    }

    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {
        customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        return accountRepository.findByCustomerId(customerId).stream()
            .map(AccountResponse::from)
            .toList();
    }

    public AccountSummaryResponse getAccountSummaryById(Long accountId) {
        return accountRepository.findSummaryById(accountId)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    public List<AccountSummaryResponse> getAccountSummariesByCustomerId(Long customerId) {
        customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        return accountRepository.findSummariesByCustomerId(customerId);
    }

    public AccountResponse updateAccountStatus(Long accountId, String status) {
        accountRepository.findById(accountId)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        accountRepository.updateStatus(accountId, status);
        Account refreshed = accountRepository.findById(accountId)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
        return AccountResponse.from(refreshed);
    }

    private String generateUniqueAccountNumber() {
        String candidate;
        do {
            long num = 100000000000L + (Math.abs(random.nextLong()) % 900000000000L);
            candidate = "SAV" + num;
        } while (accountRepository.existsByAccountNumber(candidate));
        return candidate;
    }
}
