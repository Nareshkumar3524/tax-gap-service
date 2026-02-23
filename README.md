# Tax Gap Detection & Compliance Validation Service

A Spring Boot backend service for tax auditors to verify financial transactions, compute tax gaps, run compliance rules, and generate reports.

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.x**
- **Spring Data JPA / Hibernate**
- **H2 / PostgreSQL** (configurable RDBMS)
- **Maven**

## Prerequisites

- JDK 17+
- Maven 3.8+
- (Optional) Docker for PostgreSQL

---

## How to Run the Application

### 1. Clone and build

```bash
cd tax-gap-service
mvn clean install
```

### 2. Run with embedded H2 (default)

```bash
mvn spring-boot:run
```

Application runs at: **http://localhost:8080**

### 3. Run with PostgreSQL

Create a database:

```sql
CREATE DATABASE taxgap;
```

Set in `application.properties` or `application-mysql.properties` (when using profile `mysql`):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/taxgap
spring.datasource.username=your_user
spring.datasource.password=your_password
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

Then run:

```bash
mvn spring-boot:run
```

---

## Database Setup

### H2 (default)

- No setup required. Schema is created automatically via JPA.
- Console: http://localhost:8080/h2-console  
  JDBC URL: `jdbc:h2:mem:taxgap`  
  User: `sa`  
  Password: (empty)

### PostgreSQL

1. Install PostgreSQL and create database `taxgap`.
2. Configure `spring.datasource.*` as above.
3. Tables are auto-created on startup (`spring.jpa.hibernate.ddl-auto=update`).

### Schema overview

- `transactions` – Raw transaction + validation status, expected tax, tax gap, compliance status
- `tax_rules` – Rule definitions (name, enabled, config JSON)
- `exceptions` – Exception records (transactionId, customerId, ruleName, severity, message)
- `audit_logs` – Event log (eventType, transactionId, timestamp, detailJson)

See [DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md) for full schema and ER diagram.

### Separate DB script files (MySQL)

Manual setup using SQL scripts (MySQL only):

| Script | Description |
|--------|-------------|
| `scripts/00_drop_tables.sql` | Drop all tables (optional, for reset) |
| `scripts/01_schema.sql` | Create tables and indexes (MySQL) |
| `scripts/02_seed_tax_rules.sql` | Insert default tax rules |

Run in order: **01_schema.sql** then **02_seed_tax_rules.sql**.  
See [scripts/README.md](scripts/README.md) for MySQL setup and application configuration.

---

## Sample API Calls

### 1. Upload transaction batch

```bash
curl -X POST http://localhost:8080/api/v1/transactions/batch-save \
  -H "Content-Type: application/json" \
  -d @sample-transactions.json
```

See [sample-transactions.json](docs/sample-transactions.json) for request body.

### 2. Get all exceptions (with filters)

```bash
# All exceptions
curl "http://localhost:8080/api/v1/exceptions"

# Filter by customerId
curl "http://localhost:8080/api/v1/exceptions?customerId=CUST001"

# Filter by severity
curl "http://localhost:8080/api/v1/exceptions?severity=HIGH"

# Filter by ruleName
curl "http://localhost:8080/api/v1/exceptions?ruleName=HIGH_VALUE_TRANSACTION"
```

### 3. Customer tax summary report

```bash
curl "http://localhost:8080/api/v1/reports/customer-tax-summary"
```

### 4. Exception summary report

```bash
curl "http://localhost:8080/api/v1/reports/exception-summary"
```

### 5. Get audit logs (optional)

```bash
curl "http://localhost:8080/api/v1/audit?transactionId=TX001"
```

---

## Sample JSON for Transaction Upload

File: `docs/sample-transactions.json`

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
      "reportedTax": null,
      "transactionType": "REFUND"
    }
  ]
}
```

---

## Project Structure

```
tax-gap-service/
├── src/main/java/com/taxgap/
│   ├── TaxGapApplication.java
│   ├── config/
│   ├── controller/
│   ├── domain/
│   ├── dto/
│   ├── repository/
│   ├── service/
│   │   ├── impl/
│   │   └── rule/
│   └── exception/
├── src/main/resources/
│   ├── application.properties
│   ├── application-mysql.properties
│   └── data.sql
├── src/test/java/
├── docs/
│   ├── DESIGN_ARCHITECTURE.md
│   ├── DATABASE_SCHEMA.md
│   └── sample-transactions.json
└── README.md
```

---

## Test Coverage

Run tests:

```bash
mvn test
```

Generate coverage report (JaCoCo):

```bash
mvn clean test jacoco:report
```

Report: `target/site/jacoco/index.html` (open in browser).  
Target: **40–50%** minimum line coverage (service + rule engine). For submission, take a screenshot of this report.

---

## Design & Architecture

See [docs/DESIGN_ARCHITECTURE.md](docs/DESIGN_ARCHITECTURE.md) for a 1–2 page design and architecture explanation.

---

## License

Internal use / assignment submission.
