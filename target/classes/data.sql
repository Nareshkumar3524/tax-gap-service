-- Seed default tax rules (only if table is empty; use merge/ignore for idempotency)
INSERT INTO tax_rules (rule_key, name, enabled, config_json, created_at)
SELECT 'HIGH_VALUE_TRANSACTION', 'High-Value Transaction Rule', true, '{"amountThreshold": 100000}', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM tax_rules WHERE rule_key = 'HIGH_VALUE_TRANSACTION');

INSERT INTO tax_rules (rule_key, name, enabled, config_json, created_at)
SELECT 'REFUND_VALIDATION', 'Refund Validation Rule', true, '{}', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM tax_rules WHERE rule_key = 'REFUND_VALIDATION');

INSERT INTO tax_rules (rule_key, name, enabled, config_json, created_at)
SELECT 'GST_SLAB_VIOLATION', 'GST Slab Violation Rule', true, '{"amountThreshold": 50000, "requiredTaxRate": 0.18}', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM tax_rules WHERE rule_key = 'GST_SLAB_VIOLATION');
