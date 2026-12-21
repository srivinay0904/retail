# Retail Banking Management System — Scope & Business Rules

## 1. Core Modules (In Scope)
1. **Module A — Customer Management:** Register customers, generate unique customer IDs, update details, view profiles, search by ID or name, and list a customer's accounts.
2. **Module B — Bank Account Management:** Open `SAVINGS` accounts for existing customers, generate unique account numbers, view details/balances, and toggle account status (`ACTIVE` / `INACTIVE`).
3. **Module C — Basic Banking Transactions:** Execute `DEPOSIT`, `WITHDRAWAL`, and `TRANSFER` operations atomically.
4. **Module D — Transaction History & Statements:** View chronological transaction history per account with filters for date range and transaction type.

## 2. Out of Scope ("Not Building")
- Checking accounts, Fixed Deposits (FDs), Recurring Deposits, or Loans
- Automated interest rate calculations
- Double-entry accounting ledgers or reporting microservices
- JWT / OAuth2 token flows (using Spring Security session-based authentication)
- Frontend frameworks like React or Angular (using plain HTML, CSS, and JavaScript with `fetch()`)

## 3. Core Transaction Business Rules
- **Positive Amounts:** Deposits, withdrawals, and transfers must be strictly greater than `0.00`.
- **Sufficient Funds:** Withdrawals and transfers cannot exceed the source account's available balance.
- **Active Status:** Accounts must be in `ACTIVE` status to perform or receive transactions.
- **Distinct Accounts:** An account cannot transfer funds to itself (`source_account_id != destination_account_id`).
- **Atomicity & Immutability:** Transfers execute inside `@Transactional` (debit source, credit destination, insert transaction record together, or roll back completely on failure). Transaction records are never deleted.
