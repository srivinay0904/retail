package com.bank.dto;

import com.bank.model.Account;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountResponse {
    private Long accountId;
    private String accountNumber;
    private Long customerId;
    private String accountType;
    private BigDecimal balance;
    private String status;
    private LocalDateTime createdAt;

    public static AccountResponse from(Account a) {
        AccountResponse res = new AccountResponse();
        res.accountId = a.getAccountId();
        res.accountNumber = a.getAccountNumber();
        res.customerId = a.getCustomerId();
        res.accountType = a.getAccountType();
        res.balance = a.getBalance();
        res.status = a.getStatus();
        res.createdAt = a.getCreatedAt();
        return res;
    }

    public Long getAccountId() { return accountId; }
    public String getAccountNumber() { return accountNumber; }
    public Long getCustomerId() { return customerId; }
    public String getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}