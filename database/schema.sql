-- HSBC Fraud Detection MySQL DDL
-- 更新以匹配最新的Java模型结构

-- 账户表
CREATE TABLE account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id VARCHAR(64) UNIQUE NOT NULL,
    name VARCHAR(128) NOT NULL,
    email VARCHAR(128),
    phone VARCHAR(32),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_account_id (account_id)
);

-- 交易表
CREATE TABLE transaction (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id VARCHAR(64) UNIQUE,
    account_id VARCHAR(64) NOT NULL,
    recipient_account_id VARCHAR(64),
    amount DECIMAL(18,2) NOT NULL,
    currency VARCHAR(8) DEFAULT 'USD',
    transaction_type VARCHAR(32) NOT NULL,
    timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    is_fraudulent BOOLEAN DEFAULT FALSE,
    INDEX idx_account_id (account_id),
    INDEX idx_recipient_account_id (recipient_account_id),
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_timestamp (timestamp),
    INDEX idx_is_fraudulent (is_fraudulent)
);

-- 欺诈交易表
CREATE TABLE fraudulent_transaction (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id BIGINT NOT NULL,
    detected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reason VARCHAR(500),
    FOREIGN KEY (transaction_id) REFERENCES transaction(id) ON DELETE CASCADE,
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_detected_at (detected_at)
);

-- 风险原因表
CREATE TABLE risk_reason (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id BIGINT NOT NULL,
    reason_type VARCHAR(64) NOT NULL,
    description VARCHAR(500),
    FOREIGN KEY (transaction_id) REFERENCES transaction(id) ON DELETE CASCADE,
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_reason_type (reason_type)
);
