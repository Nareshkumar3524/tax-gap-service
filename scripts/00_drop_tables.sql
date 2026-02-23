-- ============================================================
-- Tax Gap Detection Service - Drop Tables (optional)
-- Run only if you need a full reset. Order matters (foreign refs).
-- ============================================================

DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS exceptions;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS tax_rules;
