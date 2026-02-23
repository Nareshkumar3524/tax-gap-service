-- ============================================================
-- Tax Gap Detection Service - Seed Data (DML) - MySQL
-- Run after 01_schema.sql to insert default tax rules.
-- Idempotent: safe to run multiple times (skips if rule exists).
-- ============================================================

-- High-Value Transaction Rule: flag amount above threshold
-- --------------------------------------------------------
INSERT INTO tax_rules (rule_key, name, enabled, config_json, created_at)
SELECT 'HIGH_VALUE_TRANSACTION', 'High-Value Transaction Rule', 1, '{"amountThreshold": 100000}', CURRENT_TIMESTAMP
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tax_rules WHERE rule_key = 'HIGH_VALUE_TRANSACTION');


-- Refund Validation Rule: refund must not exceed total sales
-- ----------------------------------------------------------
INSERT INTO tax_rules (rule_key, name, enabled, config_json, created_at)
SELECT 'REFUND_VALIDATION', 'Refund Validation Rule', 1, '{}', CURRENT_TIMESTAMP
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tax_rules WHERE rule_key = 'REFUND_VALIDATION');


-- GST Slab Violation Rule: amount above slab must use required rate
-- ----------------------------------------------------------------
INSERT INTO tax_rules (rule_key, name, enabled, config_json, created_at)
SELECT 'GST_SLAB_VIOLATION', 'GST Slab Violation Rule', 1, '{"amountThreshold": 50000, "requiredTaxRate": 0.18}', CURRENT_TIMESTAMP
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tax_rules WHERE rule_key = 'GST_SLAB_VIOLATION');
