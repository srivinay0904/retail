package com.bank.repository;

import com.bank.dto.AccountSummaryResponse;
import com.bank.model.Account;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Account> ACCOUNT_ROW_MAPPER = (rs, rowNum) -> {
        Account a = new Account();
        a.setAccountId(rs.getLong("account_id"));
        a.setAccountNumber(rs.getString("account_number"));
        a.setCustomerId(rs.getLong("customer_id"));
        a.setAccountType(rs.getString("account_type"));
        a.setBalance(rs.getBigDecimal("balance"));
        a.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        a.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
        return a;
    };

    private static final RowMapper<AccountSummaryResponse> ACCOUNT_SUMMARY_ROW_MAPPER = (rs, rowNum) -> {
        AccountSummaryResponse dto = new AccountSummaryResponse();
        dto.setAccountId(rs.getLong("account_id"));
        dto.setAccountNumber(rs.getString("account_number"));
        dto.setAccountType(rs.getString("account_type"));
        dto.setBalance(rs.getBigDecimal("balance"));
        dto.setStatus(rs.getString("status"));
        Timestamp accTs = rs.getTimestamp("account_created_at");
        dto.setAccountCreatedAt(accTs != null ? accTs.toLocalDateTime() : null);

        dto.setCustomerId(rs.getLong("customer_id"));
        String first = rs.getString("first_name");
        String last = rs.getString("last_name");
        dto.setCustomerFullName(((first != null ? first : "") + " " + (last != null ? last : "")).trim());
        dto.setCustomerEmail(rs.getString("email"));
        dto.setCustomerPhone(rs.getString("phone"));
        return dto;
    };

    public AccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Account save(Account account) {
        String sql = """
            INSERT INTO accounts (account_number, customer_id, account_type, balance, status)
            VALUES (?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, account.getAccountNumber());
            ps.setLong(2, account.getCustomerId());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getBalance());
            ps.setString(5, account.getStatus());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            account.setAccountId(key.longValue());
        }
        return findById(account.getAccountId()).orElse(account);
    }

    public Optional<Account> findById(Long accountId) {
        String sql = """
            SELECT account_id, account_number, customer_id, account_type, balance, status, created_at
            FROM accounts
            WHERE account_id = ?
            """;
        List<Account> rows = jdbcTemplate.query(sql, ACCOUNT_ROW_MAPPER, accountId);
        return rows.stream().findFirst();
    }

    public List<Account> findByCustomerId(Long customerId) {
        String sql = """
            SELECT account_id, account_number, customer_id, account_type, balance, status, created_at
            FROM accounts
            WHERE customer_id = ?
            ORDER BY account_id DESC
            """;
        return jdbcTemplate.query(sql, ACCOUNT_ROW_MAPPER, customerId);
    }

    public Optional<AccountSummaryResponse> findSummaryById(Long accountId) {
        String sql = """
            SELECT
                a.account_id,
                a.account_number,
                a.account_type,
                a.balance,
                a.status,
                a.created_at AS account_created_at,
                c.customer_id,
                c.first_name,
                c.last_name,
                c.email,
                c.phone
            FROM accounts a
            INNER JOIN customers c ON a.customer_id = c.customer_id
            WHERE a.account_id = ?
            """;
        List<AccountSummaryResponse> rows = jdbcTemplate.query(sql, ACCOUNT_SUMMARY_ROW_MAPPER, accountId);
        return rows.stream().findFirst();
    }

    public List<AccountSummaryResponse> findSummariesByCustomerId(Long customerId) {
        String sql = """
            SELECT
                a.account_id,
                a.account_number,
                a.account_type,
                a.balance,
                a.status,
                a.created_at AS account_created_at,
                c.customer_id,
                c.first_name,
                c.last_name,
                c.email,
                c.phone
            FROM accounts a
            INNER JOIN customers c ON a.customer_id = c.customer_id
            WHERE a.customer_id = ?
            ORDER BY a.account_id DESC
            """;
        return jdbcTemplate.query(sql, ACCOUNT_SUMMARY_ROW_MAPPER, customerId);
    }

    public int updateStatus(Long accountId, String status) {
        String sql = "UPDATE accounts SET status = ? WHERE account_id = ?";
        return jdbcTemplate.update(sql, status, accountId);
    }

    public boolean existsByAccountNumber(String accountNumber) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE account_number = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, accountNumber);
        return count != null && count > 0;
    }
}
