package com.bank.repository;

import com.bank.dto.CustomerSummaryResponse;
import com.bank.model.Customer;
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
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Customer> CUSTOMER_ROW_MAPPER = (rs, rowNum) -> {
        Customer c = new Customer();
        c.setCustomerId(rs.getLong("customer_id"));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setAddress(rs.getString("address"));
        Timestamp ts = rs.getTimestamp("created_at");
        c.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
        return c;
    };

    private static final RowMapper<CustomerSummaryResponse> CUSTOMER_SUMMARY_ROW_MAPPER =
        (rs, rowNum) -> {
            CustomerSummaryResponse dto = new CustomerSummaryResponse();
            dto.setCustomerId(rs.getLong("customer_id"));
            dto.setFirstName(rs.getString("first_name"));
            dto.setLastName(rs.getString("last_name"));
            dto.setEmail(rs.getString("email"));
            dto.setPhone(rs.getString("phone"));
            dto.setAddress(rs.getString("address"));
            Timestamp ts = rs.getTimestamp("created_at");
            dto.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
            dto.setAccountCount(rs.getLong("account_count"));
            dto.setTotalBalance(rs.getBigDecimal("total_balance"));
            return dto;
        };

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Customer save(Customer customer) {
        String sql = """
            INSERT INTO customers (first_name, last_name, email, phone, address)
            VALUES (?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getAddress());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            customer.setCustomerId(key.longValue());
        }
        return findById(customer.getCustomerId()).orElse(customer);
    }

    public List<Customer> findAll() {
        String sql = """
            SELECT customer_id, first_name, last_name, email, phone, address, created_at
            FROM customers
            ORDER BY customer_id DESC
            """;
        return jdbcTemplate.query(sql, CUSTOMER_ROW_MAPPER);
    }

    public List<CustomerSummaryResponse> findAllWithAccountSummary() {
        String sql = """
            SELECT
                c.customer_id,
                c.first_name,
                c.last_name,
                c.email,
                c.phone,
                c.address,
                c.created_at,
                COUNT(a.account_id) AS account_count,
                COALESCE(SUM(a.balance), 0.00) AS total_balance
            FROM customers c
            LEFT JOIN accounts a ON c.customer_id = a.customer_id
            GROUP BY
                c.customer_id, c.first_name, c.last_name,
                c.email, c.phone, c.address, c.created_at
            ORDER BY c.customer_id DESC
            """;
        return jdbcTemplate.query(sql, CUSTOMER_SUMMARY_ROW_MAPPER);
    }

    public Optional<Customer> findById(Long id) {
        String sql = """
            SELECT customer_id, first_name, last_name, email, phone, address, created_at
            FROM customers
            WHERE customer_id = ?
            """;
        List<Customer> rows = jdbcTemplate.query(sql, CUSTOMER_ROW_MAPPER, id);
        return rows.stream().findFirst();
    }

    public List<Customer> searchByNameOrId(String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) {
            return findAll();
        }

        String likePattern = "%" + trimmed + "%";
        try {
            long id = Long.parseLong(trimmed);
            String sql = """
                SELECT customer_id, first_name, last_name, email, phone, address, created_at
                FROM customers
                WHERE customer_id = ? OR LOWER(first_name) LIKE LOWER(?) OR LOWER(last_name) LIKE LOWER(?)
                ORDER BY customer_id DESC
                """;
            return jdbcTemplate.query(sql, CUSTOMER_ROW_MAPPER, id, likePattern, likePattern);
        } catch (NumberFormatException ex) {
            String sql = """
                SELECT customer_id, first_name, last_name, email, phone, address, created_at
                FROM customers
                WHERE LOWER(first_name) LIKE LOWER(?) OR LOWER(last_name) LIKE LOWER(?)
                ORDER BY customer_id DESC
                """;
            return jdbcTemplate.query(sql, CUSTOMER_ROW_MAPPER, likePattern, likePattern);
        }
    }

    public int update(Long id, Customer customer) {
        String sql = """
            UPDATE customers
            SET first_name = ?, last_name = ?, email = ?, phone = ?, address = ?
            WHERE customer_id = ?
            """;
        return jdbcTemplate.update(
            sql,
            customer.getFirstName(),
            customer.getLastName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getAddress(),
            id
        );
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM customers WHERE LOWER(email) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    public boolean existsByEmailExcludingId(String email, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM customers WHERE LOWER(email) = LOWER(?) AND customer_id <> ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email, excludeId);
        return count != null && count > 0;
    }
}
