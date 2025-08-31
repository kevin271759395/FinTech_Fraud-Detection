-- 创建 HSBC Fraud Detection 数据库实例
-- 支持UTF8MB4字符集以处理多语言数据

CREATE DATABASE IF NOT EXISTS hsbc_fraud_detection 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE hsbc_fraud_detection;

-- 创建数据库用户（如果不存在）
CREATE USER IF NOT EXISTS 'fraud_user'@'%' IDENTIFIED BY 'secure_password@fraud_hsbc';
CREATE USER IF NOT EXISTS 'fraud_user'@'localhost' IDENTIFIED BY 'secure_password@fraud_hsbc';

-- 授予权限
GRANT ALL PRIVILEGES ON hsbc_fraud_detection.* TO 'fraud_user'@'%';
GRANT ALL PRIVILEGES ON hsbc_fraud_detection.* TO 'fraud_user'@'localhost';

-- 刷新权限
FLUSH PRIVILEGES;

-- 显示创建的数据库信息
SHOW DATABASES LIKE 'hsbc_fraud_detection';
SELECT USER, HOST FROM mysql.user WHERE USER = 'fraud_user';