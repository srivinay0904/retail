# Entity-Relationship (ER) Diagram

## Relationships Overview
1. **CUSTOMERS (1) ────< (Many) ACCOUNTS**
   - One customer can hold multiple `SAVINGS` accounts (`accounts.customer_id` references `customers.customer_id`).
2. **CUSTOMERS (1) ──── (0..1) USERS**
   - A `CUSTOMER` login account links to a `customer_id`; an `EMPLOYEE` login account has `customer_id = NULL`.
3. **ACCOUNTS (1) ────< (Many) TRANSACTIONS**
   - `transactions.source_account_id` (nullable for `DEPOSIT`) and `transactions.destination_account_id` (nullable for `WITHDRAWAL`) reference `accounts.account_id`.

## Table Schema Summary
- **`customers`:** `customer_id` (PK), `first_name`, `last_name`, `email` (UNIQUE), `phone`, `address`, `created_at`
- **`accounts`:** `account_id` (PK), `account_number` (UNIQUE), `customer_id` (FK), `account_type`, `balance`, `status`, `created_at`
- **`transactions`:** `transaction_id` (PK), `source_account_id` (FK, NULL), `destination_account_id` (FK, NULL), `transaction_type`, `amount`, `status`, `description`, `created_at`
- **`users`:** `user_id` (PK), `username` (UNIQUE), `password`, `role`, `customer_id` (FK, NULL)
