-- ============================================================
-- Tax Gap Detection Service - Database Schema (DDL) - MySQL
-- Run this script first to create all tables and indexes.
-- ============================================================

-- Transactions (raw + validation + tax gap + compliance)
-- ------------------------------------------------------
CREATE TABLE IF NOT EXISTS transactions (
    id                  BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    transaction_id      VARCHAR(64)  NOT NULL,
    date                DATE         NOT NULL,
    customer_id         VARCHAR(64)  NOT NULL,
    amount              DECIMAL(19,4) NOT NULL,
    tax_rate            DECIMAL(5,4) NOT NULL,
    reported_tax        DECIMAL(19,4),
    transaction_type    VARCHAR(20)  NOT NULL,
    validation_status   VARCHAR(20)  NOT NULL,
    failure_reasons     TEXT,
    expected_tax        DECIMAL(19,4),
    tax_gap             DECIMAL(19,4),
    compliance_status   VARCHAR(20),
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_transactions_transaction_id UNIQUE (transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;




-- Tax rules (configurable rule engine)
-- -------------------------------------
CREATE TABLE IF NOT EXISTS tax_rules (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    rule_key    VARCHAR(64)  NOT NULL,
    name        VARCHAR(128) NOT NULL,
    enabled     TINYINT(1)   NOT NULL,
    config_json TEXT,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_tax_rules_rule_key UNIQUE (rule_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;




-- Exceptions (rule failures / compliance issues)
-- ----------------------------------------------
CREATE TABLE IF NOT EXISTS exceptions (
    id             BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL,
    customer_id    VARCHAR(64) NOT NULL,
    rule_name      VARCHAR(64) NOT NULL,
    severity       VARCHAR(20) NOT NULL,
    message        TEXT,
    created_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;




-- Audit logs (ingestion, rule execution, tax computation)
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS audit_logs (
    id             BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    event_type     VARCHAR(32) NOT NULL,
    transaction_id VARCHAR(64),
    detail_json    TEXT,
    created_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


