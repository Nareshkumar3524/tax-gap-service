# Database Scripts (MySQL)

This folder has SQL scripts to set up the database for the Tax Gap Detection service. Use them when you want to create the tables and add the default rules in MySQL yourself (instead of letting the app create tables on startup).

---

## What each script does

| Step | File | What it does |
|------|------|--------------|
| 0 | `00_drop_tables.sql` | Deletes all tables. Use only when you want a full reset. |
| 1 | `01_create_Scripts.sql` | Creates all tables and the basic indexes. |
| 2 | `02_seed_tax_rules.sql` | Inserts the three default tax rules. Safe to run more than once. |
| 3 | `03_extra_indexes.sql` | Adds extra indexes to make reports and filters faster. |

Run in this order: first **01**, then **02**, then **03** (optional but recommended). Use **00** only if you want to start from scratch.

---

## How to run the scripts

### Step 1: Create the database

Open MySQL and run:

```sql
CREATE DATABASE taxgap CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taxgap;
```

### Step 2: Run the scripts

From the project folder in a terminal:

```bash
mysql -u your_user -p taxgap < scripts/01_create_Scripts.sql
mysql -u your_user -p taxgap < scripts/02_seed_tax_rules.sql
```

Replace `your_user` with your MySQL username. You will be asked for the password.

If you use the MySQL client (e.g. MySQL Workbench), you can run:

```sql
SOURCE C:/path/to/your/project/scripts/01_create_Scripts.sql;
SOURCE C:/path/to/your/project/scripts/02_seed_tax_rules.sql;
```

Use the real path to your project instead of `C:/path/to/your/project`.

### Step 3: Extra indexes for speed (optional but recommended)

If you want faster queries for customers, exceptions, and audit logs, run:

```bash
mysql -u your_user -p taxgap < scripts/03_extra_indexes.sql
```

This script adds more indexes on columns that are often used in WHERE conditions (for example `customer_id`, `compliance_status`, `severity`, `transaction_id`, `event_type`). This helps the database read data faster when you call the report and exception APIs.

### Step 4: Full reset (optional)

If you want to drop everything and run the scripts again:

```bash
mysql -u your_user -p taxgap < scripts/00_drop_tables.sql
mysql -u your_user -p taxgap < scripts/01_create_Scripts.sql
mysql -u your_user -p taxgap < scripts/02_seed_tax_rules.sql
mysql -u your_user -p taxgap < scripts/03_extra_indexes.sql
```

---

## Connect the application to MySQL

In your application properties (e.g. `application.properties` or `application-mysql.properties`), set:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/taxgap?useUnicode=true&characterEncoding=utf8
spring.datasource.username=your_user
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

Use the same username and password you use for MySQL. The app will then use the `taxgap` database and the tables you created with the scripts.

---

## Short notes

- **01_create_Scripts.sql** creates tables with InnoDB and utf8mb4. If you run it again without dropping tables first, some index commands may fail. For a clean run, use **00_drop_tables.sql** first.
- **02_seed_tax_rules.sql** only adds a rule if it does not exist yet. So you can run it multiple times without getting duplicate errors.
- **03_extra_indexes.sql** adds extra indexes that make reads faster, especially for customer reports and exception filters. You can run it again; if an index already exists, MySQL will show an error, but the schema will still be fine.
- The MySQL driver is already in the project `pom.xml`. You do not need to add it again unless you removed it.
