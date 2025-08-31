-- 检查数据库中的交易记录
SELECT * FROM transaction WHERE transaction_id = '1';

-- 查看所有交易记录
SELECT id, transaction_id, account_id, amount, status, is_fraudulent FROM transaction LIMIT 10;

-- 插入测试数据（如果没有记录的话）
INSERT INTO transaction (transaction_id, account_id, recipient_account_id, amount, currency, transaction_type, timestamp, status, is_fraudulent) 
VALUES ('1', 'ACC001', 'ACC002', 1000.00, 'USD', 'TRANSFER', NOW(), 'APPROVED', false);