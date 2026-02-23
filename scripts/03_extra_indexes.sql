-- ============================================================
-- Extra indexes for faster queries (MySQL)
-- Run AFTER 01_create_Scripts.sql has created the tables.
-- Single-column indexes are already created there.
-- This script adds only extra composite indexes.
-- ============================================================

-- Transactions: customer + compliance (for customer summary reports)
CREATE INDEX idx_tx_customer_compliance ON transactions (customer_id, compliance_status);

-- Transactions: customer + date (for date-range reports per customer)
CREATE INDEX idx_tx_customer_date ON transactions (customer_id, date);

-- Exceptions: customer + severity (for filtered exception lists)
CREATE INDEX idx_ex_customer_severity ON exceptions (customer_id, severity);

-- Audit: transaction + event type (for looking up audit trail per transaction)
CREATE INDEX idx_audit_tx_event ON audit_logs (transaction_id, event_type);
