# Tax Gap Detection Service – Design & Architecture

## 1. Overview

The service is a **backend-only** application for tax auditors. It receives batches of financial transactions, validates them, computes expected tax and tax gaps, runs configurable compliance rules, records exceptions, maintains an audit trail, and exposes summary reports. All state is persisted in a relational database (H2 or PostgreSQL).

## 2. High-Level Architecture

```
┌─────────────────┐     ┌──────────────────┐     ┌─────────────────┐
│   REST API      │────▶│  Service Layer   │────▶│  Repository     │
│  (Controllers)  │     │  (Validation,    │     │  (JPA)          │
│                 │     │   Tax Engine,    │     │                 │
│                 │     │   Rule Engine)   │     │                 │
└─────────────────┘     └────────┬───────┘     └────────┬────────┘
                                  │                      │
                                  ▼                      ▼
                         ┌──────────────────┐     ┌─────────────────┐
                         │  Audit Logger    │     │   RDBMS          │
                         │  (async/sync)    │     │  (H2/MYSQl) │
                         └──────────────────┘     └─────────────────┘
```

- **Layered architecture**: Controller → Service → Repository → Domain.
- **Single responsibility**: Each layer has a clear role; business logic lives in services and rule implementations.
- **Database as source of truth**: Transactions, rules, exceptions, and audit logs are stored in the DB so reports and filters work on real SQL.

## 3. Core Flows

### 3.1 Transaction Ingestion & Validation

1. **Batch upload** – Client sends a JSON array of transactions to `POST /api/v1/transactions/batch`.
2. **Validation** – Service validates each item:
   - Required fields present (transactionId, date, customerId, amount, taxRate, transactionType).
   - `amount > 0`.
   - Valid date format (e.g. `yyyy-MM-dd`).
   - `transactionType` in {SALE, REFUND, EXPENSE}.
3. **Persistence** – Each transaction is stored with:
   - Raw payload (or key fields).
   - `validationStatus`: SUCCESS / FAILURE.
   - `failureReasons` (e.g. list of messages) when validation fails.
4. **Audit** – An INGESTION event is logged per batch/transaction with relevant detail (e.g. count, status).

Only **valid** transactions proceed to tax calculation and rule execution.

### 3.2 Tax Gap Calculation Engine

For each **valid** transaction:

- **Expected tax**: `expectedTax = amount × taxRate`
- **Tax gap**: `taxGap = expectedTax − reportedTax` (null `reportedTax` handled separately)
- **Compliance status**:
  - `|taxGap| ≤ 1` → COMPLIANT
  - `taxGap > 1` → UNDERPAID
  - `taxGap < -1` → OVERPAID
  - `reportedTax` missing → NON_COMPLIANT

Results (expectedTax, taxGap, complianceStatus) are stored on the transaction record. A TAX_COMPUTATION audit event is written with old/new or key values.

### 3.3 Configurable Rule Engine (DB-Driven)

- **Storage**: Rules are stored in a `tax_rules` table with:
  - Identifier, name, enabled flag.
  - JSON configuration (e.g. thresholds, slab rates).
- **Execution**: For each valid transaction, the engine loads all **enabled** rules and runs them in order. Each rule can:
  - Read transaction and context (e.g. other transactions for REFUND checks).
  - Create exception records (transactionId, customerId, ruleName, severity, message).
  - Optionally set flags on the transaction.
- **Audit**: A RULE_EXECUTION event is logged per rule execution with rule name and outcome.

**Mandatory rules implemented:**

- **High-Value Transaction**: If `amount > threshold` (from rule config), create an exception.
- **Refund Validation**: For REFUND type, ensure refund amount does not exceed total original sale amount for that customer (query past SALE transactions).
- **GST Slab Violation**: If amount exceeds a slab threshold (from config) but `taxRate` is lower than the required slab rate, create an exception.

Rules are pluggable: new rules can be added as new beans implementing a common rule interface and registered with the engine.

### 3.4 Exception Management

- **Creation**: Exceptions are created when:
  - Any rule fails or flags an issue.
  - Tax compliance is NON_COMPLIANT (e.g. missing reported tax) if we choose to model that as an exception.
- **Storage**: Each exception has: transactionId, customerId, ruleName, severity (HIGH/MEDIUM/LOW), message, timestamp.
- **APIs**: 
  - Get all exceptions with optional filters: `customerId`, `severity`, `ruleName`.
  - Pagination and sorting can be added for large lists.

### 3.5 Audit Logging

- **Events**: INGESTION, RULE_EXECUTION, TAX_COMPUTATION.
- **Payload**: eventType, transactionId, timestamp, detailJson (old/new values or rule info).
- **Storage**: Dedicated `audit_logs` table; queryable by transactionId, time range, eventType for auditor use.

### 3.6 Reporting

- **Customer Tax Summary**: 
  - One row per customer: totalAmount, totalReportedTax, totalExpectedTax, totalTaxGap.
  - Compliance score: `100 − (nonCompliantCount / totalTransactions × 100)`.
  - Implemented via SQL aggregation (e.g. native query or JPQL group by customerId).
- **Exception Summary**:
  - Total exceptions, count by severity, count by customer.
  - Implemented via SQL group by severity and customerId.

Reports use the same RDBMS as the rest of the app (no in-memory DB); indexes on customerId, severity, ruleName, and transactionId improve performance.

## 4. Technology Choices

| Concern           | Choice                | Rationale                                      |
|------------------|-----------------------|------------------------------------------------|
| Runtime          | Java 17               | Assignment requirement; LTS.                  |
| Framework        | Spring Boot 3.x       | REST, JPA, and ecosystem support.              |
| Persistence      | JPA/Hibernate + RDBMS | Relational model fits transactions and rules. |
| Rule engine      | DB-driven + Java     | Rules can be enabled/disabled and configured without code change. |
| Database         | H2 (default), MYSQL | Easy local run; real DB for production.   |

## 5. Security & Production Notes

- Authentication/authorization is not implemented (assignment scope); in production, add Spring Security and role-based access for auditors.
- Input validation and sanitization are applied at the service layer to avoid invalid data and injection.
- For high throughput, consider async processing of batches and async audit logging; the current design can be extended in that direction.

---

This document summarizes the design and architecture of the Tax Gap Detection & Compliance Validation Service in 1–2 pages. For schema details, see [DATABASE_SCHEMA.md](DATABASE_SCHEMA.md).
