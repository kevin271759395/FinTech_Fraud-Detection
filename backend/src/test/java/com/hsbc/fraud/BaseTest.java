package com.hsbc.fraud;

import com.hsbc.fraud.model.Transaction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 测试基类，提供通用的测试工具方法和配置
 */
@SpringJUnitConfig
public abstract class BaseTest {

    /**
     * 创建测试用的交易对象
     */
    protected Transaction createTestTransaction() {
        return createTransaction(
            generateTransactionId(),
            "ACC001",
            "ACC002",
            new BigDecimal("5000")
        );
    }

    /**
     * 创建指定参数的交易对象
     */
    protected Transaction createTransaction(String transactionId, String accountId, 
                                         String recipientAccountId, BigDecimal amount) {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setAccountId(accountId);
        transaction.setRecipientAccountId(recipientAccountId);
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setStatus("PENDING");
        transaction.setFraudulent(false);
        return transaction;
    }

    /**
     * 创建高金额交易（超过默认阈值）
     */
    protected Transaction createHighAmountTransaction() {
        return createTransaction(
            generateTransactionId(),
            "ACC001",
            "ACC002",
            new BigDecimal("15000")
        );
    }

    /**
     * 创建涉及可疑账户的交易
     */
    protected Transaction createSuspiciousAccountTransaction() {
        return createTransaction(
            generateTransactionId(),
            "SUSP001",
            "ACC002",
            new BigDecimal("5000")
        );
    }

    /**
     * 创建边界值交易（等于阈值）
     */
    protected Transaction createThresholdTransaction() {
        return createTransaction(
            generateTransactionId(),
            "ACC001",
            "ACC002",
            new BigDecimal("10000")
        );
    }

    /**
     * 生成唯一的交易ID
     */
    protected String generateTransactionId() {
        return "TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * 验证交易是否为欺诈交易
     */
    protected void assertFraudulentTransaction(Transaction transaction) {
        assert transaction.isFraudulent() : "交易应该被标记为欺诈";
        assert "FLAGGED_FOR_REVIEW".equals(transaction.getStatus()) : "交易状态应该为待审核";
    }

    /**
     * 验证交易是否为正常交易
     */
    protected void assertNormalTransaction(Transaction transaction) {
        assert !transaction.isFraudulent() : "交易不应该被标记为欺诈";
        assert "APPROVED".equals(transaction.getStatus()) : "交易状态应该为已批准";
    }

    /**
     * 创建指定时间的交易
     */
    protected Transaction createTransactionWithTimestamp(LocalDateTime timestamp) {
        Transaction transaction = createTestTransaction();
        transaction.setTimestamp(timestamp);
        return transaction;
    }

    /**
     * 创建指定状态的交易
     */
    protected Transaction createTransactionWithStatus(String status) {
        Transaction transaction = createTestTransaction();
        transaction.setStatus(status);
        return transaction;
    }
}