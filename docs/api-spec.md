# REST API Specification & Access Control

## 1. Roles & Permissions Matrix
- **`ROLE_EMPLOYEE` (Bank Employee):** Registers/updates/searches customers, opens/activates/deactivates accounts, executes deposits and withdrawals, and views all accounts and transaction histories.
- **`ROLE_CUSTOMER` (Customer):** Views own profile/accounts/balances, transfers funds from own active accounts (to own or other customers' active accounts), and views own transaction history.

---

## 2. Endpoint Matrix

| # | Method | Endpoint | Allowed Roles | Ownership / Access Rule |
|---|---|---|---|---|
| 1 | `POST` | `/api/customers` | `EMPLOYEE` | Registers a new customer |
| 2 | `GET` | `/api/customers` | `EMPLOYEE` | Lists/searches all customers (by ID or name) |
| 3 | `GET` | `/api/customers/{id}` | `EMPLOYEE`, `CUSTOMER` | `CUSTOMER` can only view their own `id` |
| 4 | `PUT` | `/api/customers/{id}` | `EMPLOYEE` | Updates customer details |
| 5 | `POST` | `/api/accounts` | `EMPLOYEE` | Opens a new `SAVINGS` account |
| 6 | `GET` | `/api/accounts/{id}` | `EMPLOYEE`, `CUSTOMER` | `CUSTOMER` must own account `id` |
| 7 | `GET` | `/api/accounts/customer/{id}` | `EMPLOYEE`, `CUSTOMER` | `CUSTOMER` can only view their own `id` |
| 8 | `PATCH` | `/api/accounts/{id}/status` | `EMPLOYEE` | Activates or deactivates an account (`ACTIVE`/`INACTIVE`) |
| 9 | `POST` | `/api/transactions/deposit` | `EMPLOYEE` | Teller deposit into an `ACTIVE` account |
| 10 | `POST` | `/api/transactions/withdraw` | `EMPLOYEE` | Teller withdrawal from an `ACTIVE` account |
| 11 | `POST` | `/api/transactions/transfer` | `CUSTOMER` | `CUSTOMER` must own `sourceAccountId` |
| 12 | `GET` | `/api/transactions/account/{id}` | `EMPLOYEE`, `CUSTOMER` | `CUSTOMER` must own account `id` (supports date/type filters) |

*(Plus Spring Security `/login` and `/logout` endpoints for session-based authentication.)*

---

## 3. JSON Payload Contracts

### Customer Payloads
- **Request (`POST` / `PUT`):**
  ```json
  {
    "firstName": "Aarav",
    "lastName": "Sharma",
    "email": "aarav.sharma@example.com",
    "phone": "+919876543210",
    "address": "Hyderabad, Telangana"
  }
  ```
- **Response (`200 OK` / `201 Created`):**
  ```json
  {
    "customerId": 1,
    "firstName": "Aarav",
    "lastName": "Sharma",
    "email": "aarav.sharma@example.com",
    "phone": "+919876543210",
    "address": "Hyderabad, Telangana",
    "createdAt": "2026-12-21T20:50:00Z"
  }
  ```

### Account Payloads
- **Open Account Request (`POST /api/accounts`):**
  ```json
  {
    "customerId": 1,
    "initialDeposit": 5000.00
  }
  ```
- **Update Status Request (`PATCH /api/accounts/{id}/status`):**
  ```json
  {
    "status": "INACTIVE"
  }
  ```
- **Account Response:**
  ```json
  {
    "accountId": 101,
    "accountNumber": "SB100000101",
    "customerId": 1,
    "accountType": "SAVINGS",
    "balance": 5000.00,
    "status": "ACTIVE",
    "createdAt": "2026-12-21T20:52:00Z"
  }
  ```

### Transaction Payloads
- **Deposit / Withdraw Request (`POST /api/transactions/deposit` or `/withdraw`):**
  ```json
  {
    "accountId": 101,
    "amount": 1500.00,
    "description": "Branch cash deposit"
  }
  ```
- **Transfer Request (`POST /api/transactions/transfer`):**
  ```json
  {
    "sourceAccountId": 101,
    "destinationAccountId": 102,
    "amount": 2000.00,
    "description": "Rent transfer"
  }
  ```
- **Transaction Response (`201 Created` & History Items):**
  ```json
  {
    "transactionId": 5001,
    "sourceAccountId": 101,
    "destinationAccountId": 102,
    "transactionType": "TRANSFER",
    "amount": 2000.00,
    "status": "SUCCESS",
    "description": "Rent transfer",
    "createdAt": "2026-12-21T20:55:00Z"
  }
  ```
