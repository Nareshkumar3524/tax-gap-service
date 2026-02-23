# Database Schema – Tax Gap Detection Service

## Entity-Relationship Overview

```
┌─────────────────────┐       ┌─────────────────────┐
│   transactions      │       │   tax_rules         │
├─────────────────────┤       ├─────────────────────┤
│ id (PK)             │       │ id (PK)             │
│ transaction_id (UK) │       │ rule_key (UK)       │
│ date                │       │ name                │
│ customer_id         │       │ enabled             │
│ amount              │       │ config_json         │
│ tax_rate            │       │ created_at          │
│ reported_tax        │       └─────────────────────┘
│ transaction_type    │
│ validation_status   │
│ failure_reasons     │
│ expected_tax        │       ┌─────────────────────┐
│ tax_gap             │       │   exceptions        │
│ compliance_status   │       ├─────────────────────┤
│ created_at          │──────▶│ id (PK)             │
└─────────────────────┘       │ transaction_id (FK) │
                              │ customer_id         │
                              │ rule_name           │
                              │ severity            │
                              │ message             │
                              │ created_at          │
                              └─────────────────────┘

                              ┌─────────────────────┐
                              │   audit_logs        │
                              ├─────────────────────┤
                              │ id (PK)             │
                              │ event_type         │
                              │ transaction_id      │
                              │ detail_json         │
                              │ created_at          │
                              └─────────────────────┘
```

## Table Definitions

### transactions

| Column              | Type           | Constraints  | Description |
|---------------------|----------------|-------------|-------------|
| id                  | BIGINT         | PK, Auto    | Surrogate key |
| transaction_id      | VARCHAR(64)    | NOT NULL, UK| Business transaction ID |
| date                | DATE           | NOT NULL    | Transaction date |
| customer_id         | VARCHAR(64)    | NOT NULL    | Customer identifier |
| amount              | DECIMAL(19,4)  | NOT NULL    | Transaction amount |
| tax_rate            | DECIMAL(5,4)   | NOT NULL    | Tax rate (e.g. 0.18) |
| reported_tax        | DECIMAL(19,4)  | NULL        | Tax reported by customer |
| transaction_type    | VARCHAR(20)    | NOT NULL    | SALE, REFUND, EXPENSE |
| validation_status   | VARCHAR(20)    | NOT NULL    | SUCCESS, FAILURE |
| failure_reasons     | TEXT/JSON      | NULL        | Validation error messages |
| expected_tax        | DECIMAL(19,4)  | NULL        | amount * tax_rate |
| tax_gap             | DECIMAL(19,4)  | NULL        | expected_tax - reported_tax |
| compliance_status   | VARCHAR(20)    | NULL        | COMPLIANT, UNDERPAID, OVERPAID, NON_COMPLIANT |
| created_at          | TIMESTAMP      | NOT NULL    | Record creation time |

**Indexes:** `customer_id`, `transaction_id` (unique), `date`, `compliance_status`.

---

### tax_rules

| Column       | Type         | Constraints  | Description |
|--------------|--------------|-------------|-------------|
| id           | BIGINT       | PK, Auto    | Surrogate key |
| rule_key     | VARCHAR(64)  | NOT NULL, UK| Rule identifier (e.g. HIGH_VALUE) |
| name         | VARCHAR(128) | NOT NULL    | Display name |
| enabled      | BOOLEAN      | NOT NULL    | Whether rule is active |
| config_json  | TEXT/JSON    | NULL        | Thresholds, slab rates, etc. |
| created_at   | TIMESTAMP    | NOT NULL    | Record creation time |

**Indexes:** `rule_key` (unique), `enabled`.

---

### exceptions

| Column         | Type        | Constraints | Description |
|----------------|-------------|------------|-------------|
| id             | BIGINT      | PK, Auto   | Surrogate key |
| transaction_id | VARCHAR(64) | NOT NULL   | Links to transactions.transaction_id |
| customer_id    | VARCHAR(64) | NOT NULL   | Customer identifier |
| rule_name      | VARCHAR(64) | NOT NULL   | Rule that raised exception |
| severity       | VARCHAR(20) | NOT NULL   | HIGH, MEDIUM, LOW |
| message        | TEXT        | NULL       | Exception description |
| created_at     | TIMESTAMP   | NOT NULL   | When exception was created |

**Indexes:** `transaction_id`, `customer_id`, `severity`, `rule_name`, `created_at`.

---

### audit_logs

| Column         | Type        | Constraints | Description |
|----------------|-------------|------------|-------------|
| id             | BIGINT      | PK, Auto   | Surrogate key |
| event_type     | VARCHAR(32) | NOT NULL   | INGESTION, RULE_EXECUTION, TAX_COMPUTATION |
| transaction_id | VARCHAR(64) | NULL       | Related transaction (if any) |
| detail_json    | TEXT/JSON   | NULL       | Event payload |
| created_at     | TIMESTAMP   | NOT NULL   | Event time |

**Indexes:** `event_type`, `transaction_id`, `created_at`.

---

## Schema Diagram (ER)

```
┌──────────────────────────────────────────────────────────────────┐
│ transactions                                                      │
├──────────────────────────────────────────────────────────────────┤
│ id (PK)  transaction_id (UK)  date  customer_id  amount          │
│ tax_rate  reported_tax  transaction_type  validation_status       │
│ failure_reasons  expected_tax  tax_gap  compliance_status         │
│ created_at                                                         │
└──────────────────────────────────────────────────────────────────┘
         │
         │ 1
         │
         │ * (exceptions reference transaction_id as business key)
         ▼
┌──────────────────────────────────────────────────────────────────┐
│ exceptions                                                         │
├──────────────────────────────────────────────────────────────────┤
│ id (PK)  transaction_id  customer_id  rule_name  severity         │
│ message  created_at                                                  │
└──────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────┐
│ tax_rules                                                          │
├──────────────────────────────────────────────────────────────────┤
│ id (PK)  rule_key (UK)  name  enabled  config_json  created_at    │
└──────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────┐
│ audit_logs                                                         │
├──────────────────────────────────────────────────────────────────┤
│ id (PK)  event_type  transaction_id  detail_json  created_at      │
└──────────────────────────────────────────────────────────────────┘
```

## JPA / Hibernate

- Schema is created/updated via Hibernate DDL (`spring.jpa.hibernate.ddl-auto=update` or `create` for dev).
- All entities use `@Table` and appropriate `@Column` types; config is stored as TEXT/JSON string.

## Seed Data

- `src/main/resources/data.sql` inserts default rules (HIGH_VALUE_TRANSACTION, REFUND_VALIDATION, GST_SLAB_VIOLATION) when the table is empty so the rule engine works out of the box.
