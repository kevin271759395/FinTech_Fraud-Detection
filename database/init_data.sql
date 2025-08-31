-- HSBC Fraud Detection MySQL 初始数据 DML
-- 更新以匹配新的数据库模式

-- 插入测试账户数据
INSERT INTO account (account_id, name, email, phone, created_at) VALUES
('ACC001', 'Alice Johnson', 'alice@hsbc.com', '13800000001', NOW()),
('ACC002', 'Bob Smith', 'bob@hsbc.com', '13800000002', NOW()),
('ACC003', 'Charlie Brown', 'charlie@hsbc.com', '13800000003', NOW()),
('SUSP001', 'Suspicious Account 1', 'susp1@example.com', '13800000004', NOW()),
('SUSP002', 'Suspicious Account 2', 'susp2@example.com', '13800000005', NOW()),
('SUSP003', 'Suspicious Account 3', 'susp3@example.com', '13800000006', NOW());

-- 插入测试交易数据
INSERT INTO transaction (transaction_id, account_id, recipient_account_id, amount, currency, transaction_type, timestamp, status, is_fraudulent) VALUES
('TXN001', 'ACC001', 'ACC002', 1000.00, 'USD', 'TRANSFER', NOW(), 'COMPLETED', FALSE),
('TXN002', 'ACC002', 'ACC003', 15000.00, 'USD', 'PAYMENT', NOW(), 'FLAGGED', TRUE),
('TXN003', 'ACC003', 'ACC001', 5000.00, 'USD', 'DEPOSIT', NOW(), 'COMPLETED', FALSE),
('TXN004', 'SUSP001', 'ACC002', 2000.00, 'USD', 'TRANSFER', NOW(), 'FLAGGED', TRUE),
('TXN005', 'ACC001', 'ACC003', 500.00, 'USD', 'PAYMENT', NOW(), 'COMPLETED', FALSE);

-- 插入欺诈交易记录
INSERT INTO fraudulent_transaction (transaction_id, detected_at, reason) VALUES
((SELECT id FROM transaction WHERE transaction_id = 'TXN002'), NOW(), 'High amount transaction exceeding threshold'),
((SELECT id FROM transaction WHERE transaction_id = 'TXN004'), NOW(), 'Transaction from suspicious account');

-- 插入风险原因数据
INSERT INTO risk_reason (transaction_id, reason_type, description) VALUES
((SELECT id FROM transaction WHERE transaction_id = 'TXN002'), 'HIGH_AMOUNT', 'Transaction amount exceeds 10000 USD threshold'),
((SELECT id FROM transaction WHERE transaction_id = 'TXN004'), 'SUSPICIOUS_ACCOUNT', 'Transaction involves account in suspicious list'),
((SELECT id FROM transaction WHERE transaction_id = 'TXN002'), 'UNUSUAL_PATTERN', 'Transaction pattern deviates from normal behavior');
