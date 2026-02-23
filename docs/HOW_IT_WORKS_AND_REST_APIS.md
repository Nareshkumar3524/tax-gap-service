# How the Tax Gap Service Works & What Each REST API Is For

This document explains **how the application works** end-to-end and **what each REST API does** (why it exists and when to use it).

---

## 1. Big Picture: What Happens When You Upload Transactions

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│  CLIENT sends batch of transactions (POST /api/v1/transactions/batch-save)            │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 1: VALIDATION (per transaction)                                           │
│  • Check: transactionId, date, customerId, amount, taxRate, transactionType     │
│  • Check: amount > 0                                                             │
│  • If FAIL → save transaction with status FAILURE + failure reasons, skip rest  │
│  • If SUCCESS → continue                                                         │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 2: TAX GAP CALCULATION (for valid transactions only)                       │
│  • expectedTax = amount × taxRate                                                 │
│  • taxGap = expectedTax − reportedTax                                             │
│  • Set complianceStatus: COMPLIANT | UNDERPAID | OVERPAID | NON_COMPLIANT       │
│  • If reportedTax missing → NON_COMPLIANT + create exception                      │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 3: RULE ENGINE (for valid transactions only)                               │
│  • Load all enabled rules from DB (tax_rules table)                              │
│  • Run each rule: High-Value, Refund Validation, GST Slab Violation              │
│  • If a rule fails → create an EXCEPTION record (transactionId, ruleName, etc.)   │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 4: AUDIT LOGGING                                                           │
│  • Log INGESTION (each transaction received)                                     │
│  • Log TAX_COMPUTATION (expectedTax, taxGap, complianceStatus)                   │
│  • Log RULE_EXECUTION (which rule ran, result)                                    │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  RESPONSE: BatchUploadResponse (totalReceived, successCount, failureCount,      │
│            list of { transactionId, status, failureReasons } per transaction)    │
└─────────────────────────────────────────────────────────────────────────────────┘
```

So: **one upload API** triggers validation, tax gap calculation, rule checks, exception creation, and audit logging. The **other APIs** let you **read** the results: exceptions, reports, and audit logs.

---

## 2. REST APIs – What Each One Is For

Base URL (when running locally): **`http://localhost:8080`**

---

### API 1: Upload Transaction Batch

| What | Detail |
|------|--------|
| **URL** | `POST /api/v1/transactions/batch-save` |
| **Purpose** | **Upload a batch of financial transactions** so the system can validate them, compute tax gaps, run compliance rules, and store everything. This is the **main entry point** for data. |
| **When to use** | When tax auditors receive a file or list of transactions from customers and need to load them into the system for checking. |
| **Request body** | JSON with a list of transactions (see sample below). |
| **Response** | Counts (total received, success, failure) and per-transaction result (transactionId, status SUCCESS/FAILURE, failureReasons if any). |

**Sample request body:**

```json
{
  "transactions": [
    {
      "transactionId": "TX001",
      "date": "2024-01-15",
      "customerId": "CUST001",
      "amount": 10000.00,
      "taxRate": 0.18,
      "reportedTax": 1800.00,
      "transactionType": "SALE"
    },
    {
      "transactionId": "TX002",
      "date": "2024-01-16",
      "customerId": "CUST002",
      "amount": 5000.00,
      "taxRate": 0.12,
      "reportedTax": 600.00,
      "transactionType": "SALE"
    },
    {
      "transactionId": "TX003",
      "date": "2024-01-17",
      "customerId": "CUST001",
      "amount": 2000.00,
      "taxRate": 0.18,
      "reportedTax": 360.00,
      "transactionType": "REFUND"
    },
    {
      "transactionId": "TX004",
      "date": "2024-01-18",
      "customerId": "CUST003",
      "amount": 150000.00,
      "taxRate": 0.05,
      "reportedTax": 7500.00,
      "transactionType": "SALE"
    },
    {
      "transactionId": "TX005",
      "date": "2024-01-19",
      "customerId": "CUST001",
      "amount": 500.00,
      "taxRate": 0.18,
      "reportedTax": 89.00,
      "transactionType": "EXPENSE"
    }
  ]
}
```

**Sample response:**

```json
{
  "totalReceived": 1,
  "successCount": 1,
  "failureCount": 0,
  "results": [
    { "transactionId": "TX001", "status": "SUCCESS", "failureReasons": null }
  ]
}
```

**What happens inside:** Each transaction is validated → if valid, tax gap is computed and saved → all enabled DB rules run → exceptions and audit logs are created as needed.

---

### API 2: Get Exceptions (with optional filters)

| What | Detail |
|------|--------|
| **URL** | `GET /api/v1/exceptions` |
| **Purpose** | **Get all exception records** (problems found by tax gap logic or rules). You can filter by customer, severity, or rule name. |
| **When to use** | When auditors want to see what went wrong: which transactions failed which rules, or which had missing/wrong tax. |
| **Query params (all optional)** | `customerId`, `severity` (HIGH/MEDIUM/LOW), `ruleName` |
| **Response** | List of exceptions: transactionId, customerId, ruleName, severity, message, timestamp. |

**Examples:**

- All exceptions:  
  `GET /api/v1/exceptions`
- Only for one customer:  
  `GET /api/v1/exceptions?customerId=CUST001`
- Only high severity:  
  `GET /api/v1/exceptions?severity=HIGH`
- Only from a specific rule:  
  `GET /api/v1/exceptions?ruleName=HIGH_VALUE_TRANSACTION`

**What it’s for:** Exceptions are **created automatically** when you upload (by tax gap logic or rules). This API is only for **reading** them and filtering.

---

### API 3: Customer Tax Summary Report

| What | Detail |
|------|--------|
| **URL** | `GET /api/v1/reports/customer-tax-summary` |
| **Purpose** | **Per-customer summary**: total amount, total reported tax, total expected tax, total tax gap, and a **compliance score** (0–100). |
| **When to use** | When auditors need a high-level view: “How is each customer doing? How much tax gap? How compliant?” |
| **Response** | One row per customer with: customerId, totalAmount, totalReportedTax, totalExpectedTax, totalTaxGap, complianceScore, totalTransactions, nonCompliantTransactions. |

**Sample response:**

```json
[
  {
    "customerId": "CUST001",
    "totalAmount": 15000.00,
    "totalReportedTax": 2700.00,
    "totalExpectedTax": 2700.00,
    "totalTaxGap": 0.00,
    "complianceScore": 100.0,
    "totalTransactions": 2,
    "nonCompliantTransactions": 0
  }
]
```

**What it’s for:** Reporting only. It aggregates **already stored** valid transactions (from the upload API) and computes totals and compliance score.

---

### API 4: Exception Summary Report

| What | Detail |
|------|--------|
| **URL** | `GET /api/v1/reports/exception-summary` |
| **Purpose** | **Summary of exceptions**: total count, count by severity (HIGH/MEDIUM/LOW), and count per customer. |
| **When to use** | When auditors want “how many issues in total?” and “how many per severity / per customer?” without listing every exception. |
| **Response** | totalExceptions, countBySeverity (map), countByCustomer (map). |

**Sample response:**

```json
{
  "totalExceptions": 5,
  "countBySeverity": {
    "HIGH": 2,
    "MEDIUM": 2,
    "LOW": 1
  },
  "countByCustomer": {
    "CUST001": 3,
    "CUST002": 2
  }
}
```

**What it’s for:** Reporting only. It summarizes the **same exception records** you can list with the exceptions API.

---

### API 5: Get Audit Logs

| What | Detail |
|------|--------|
| **URL** | `GET /api/v1/audit` |
| **Purpose** | **Read the audit trail**: who (which transaction) did what (ingestion, tax computation, rule execution) and when. |
| **When to use** | When auditors need to trace back: “What happened for this transaction?” or “Show me all events.” |
| **Query params (optional)** | `transactionId` – if given, returns only logs for that transaction. |
| **Response** | List of audit entries: eventType (INGESTION / RULE_EXECUTION / TAX_COMPUTATION), transactionId, detailJson, createdAt. |

**Examples:**

- All audit logs:  
  `GET /api/v1/audit`
- Only for one transaction:  
  `GET /api/v1/audit?transactionId=TX001`

**What it’s for:** Audit logs are **written automatically** during upload (ingestion, tax computation, rule execution). This API is only for **reading** them.

---

## 3. How the REST APIs Relate to Each Other

| API | Role | Writes data? | Reads data? |
|-----|------|--------------|-------------|
| **POST /api/v1/transactions/batch** | Main entry: upload transactions | ✅ Yes (transactions, exceptions, audit_logs) | No |
| **GET /api/v1/exceptions** | List/filter exceptions | No | ✅ Yes |
| **GET /api/v1/reports/customer-tax-summary** | Customer-level tax report | No | ✅ Yes (transactions) |
| **GET /api/v1/reports/exception-summary** | Exception counts | No | ✅ Yes (exceptions) |
| **GET /api/v1/audit** | Audit trail | No | ✅ Yes (audit_logs) |

So:

- **One API writes:** upload batch. It drives validation, tax gap, rules, exceptions, and audit.
- **All other APIs only read:** they show exceptions, reports, and audit logs that were created when data was uploaded.

---

## 4. Quick Reference: All REST Endpoints

| Method | Endpoint | What it’s for |
|--------|----------|----------------|
| POST | `/api/v1/transactions/batch` | Upload transactions → validate, compute tax gap, run rules, create exceptions, audit |
| GET | `/api/v1/exceptions` | Get exceptions (optional: filter by customerId, severity, ruleName) |
| GET | `/api/v1/reports/customer-tax-summary` | Per-customer tax summary + compliance score |
| GET | `/api/v1/reports/exception-summary` | Total exceptions, by severity, by customer |
| GET | `/api/v1/audit` | Audit logs (optional: filter by transactionId) |

---

## 5. Summary in One Sentence Each

- **POST /transactions/batch** – Give me your transactions; I’ll validate them, compute tax gaps, run rules, save exceptions and audit.
- **GET /exceptions** – Show me the problems you found (optionally by customer/severity/rule).
- **GET /reports/customer-tax-summary** – Show me each customer’s tax totals and compliance score.
- **GET /reports/exception-summary** – Show me how many exceptions there are overall and by severity/customer.
- **GET /audit** – Show me the audit trail (optionally for one transaction).

This is how the system works and what each REST API is given for.
