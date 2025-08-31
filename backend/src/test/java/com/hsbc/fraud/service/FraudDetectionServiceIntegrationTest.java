package com.hsbc.fraud.service;

import com.hsbc.fraud.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "fraud.detection.amount-threshold=10000.0",
    "fraud.detection.suspicious-accounts=SUSP001,SUSP002,SUSP003"
})
@DisplayName("FraudDetectionService Integration Tests")
public class FraudDetectionServiceIntegrationTest {

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Test
    @DisplayName("集成测试 - 正常交易应该通过欺诈检测")
    void detectFraud_NormalTransaction_ShouldPass() {
        // Given
        Transaction transaction = createTransaction("TXN001", "ACC001", "ACC002", new BigDecimal("5000"));

        // When
        boolean result = fraudDetectionService.detectFraud(transaction);

        // Then
        assertFalse(result, "正常交易应该通过欺诈检测");
    }

    @Test
    @DisplayName("集成测试 - 高金额交易应该被检测为欺诈")
    void detectFraud_HighAmountTransaction_ShouldDetectFraud() {
        // Given
        Transaction transaction = createTransaction("TXN002", "ACC001", "ACC002", new BigDecimal("15000"));

        // When
        boolean result = fraudDetectionService.detectFraud(transaction);

        // Then
        assertTrue(result, "高金额交易应该被检测为欺诈");
    }

    @Test
    @DisplayName("集成测试 - 可疑账户交易应该被检测为欺诈")
    void detectFraud_SuspiciousAccountTransaction_ShouldDetectFraud() {
        // Given
        Transaction transaction = createTransaction("TXN003", "SUSP001", "ACC002", new BigDecimal("5000"));

        // When
        boolean result = fraudDetectionService.detectFraud(transaction);

        // Then
        assertTrue(result, "涉及可疑账户的交易应该被检测为欺诈");
    }

    @Test
    @DisplayName("集成测试 - 可疑收款账户交易应该被检测为欺诈")
    void detectFraud_SuspiciousRecipientTransaction_ShouldDetectFraud() {
        // Given
        Transaction transaction = createTransaction("TXN004", "ACC001", "SUSP002", new BigDecimal("5000"));

        // When
        boolean result = fraudDetectionService.detectFraud(transaction);

        // Then
        assertTrue(result, "收款账户为可疑账户的交易应该被检测为欺诈");
    }

    @Test
    @DisplayName("集成测试 - 处理欺诈交易应该正确设置所有字段")
    void handleFraudulentTransaction_ShouldSetAllFieldsCorrectly() {
        // Given
        Transaction transaction = createTransaction("TXN005", "ACC001", "ACC002", new BigDecimal("5000"));
        transaction.setStatus("PENDING");
        transaction.setFraudulent(false);

        // When
        fraudDetectionService.handleFraudulentTransaction(transaction);

        // Then
        assertTrue(transaction.isFraudulent(), "交易应该被标记为欺诈");
        assertEquals("FLAGGED_FOR_REVIEW", transaction.getStatus(), "交易状态应该被设置为待审核");
    }

    @Test
    @DisplayName("集成测试 - 边界值测试：等于阈值的交易")
    void detectFraud_AmountEqualToThreshold_ShouldNotDetectFraud() {
        // Given
        Transaction transaction = createTransaction("TXN006", "ACC001", "ACC002", new BigDecimal("10000.00"));

        // When
        boolean result = fraudDetectionService.detectFraud(transaction);

        // Then
        assertFalse(result, "等于阈值的交易不应该被检测为欺诈");
    }

    @Test
    @DisplayName("集成测试 - 边界值测试：刚好超过阈值的交易")
    void detectFraud_AmountJustAboveThreshold_ShouldDetectFraud() {
        // Given
        Transaction transaction = createTransaction("TXN007", "ACC001", "ACC002", new BigDecimal("10000.01"));

        // When
        boolean result = fraudDetectionService.detectFraud(transaction);

        // Then
        assertTrue(result, "刚好超过阈值的交易应该被检测为欺诈");
    }

    @Test
    @DisplayName("集成测试 - 复合条件：高金额且涉及可疑账户")
    void detectFraud_HighAmountAndSuspiciousAccount_ShouldDetectFraud() {
        // Given
        Transaction transaction = createTransaction("TXN008", "SUSP001", "ACC002", new BigDecimal("15000"));

        // When
        boolean result = fraudDetectionService.detectFraud(transaction);

        // Then
        assertTrue(result, "高金额且涉及可疑账户的交易应该被检测为欺诈");
    }

    @Test
    @DisplayName("集成测试 - 发送欺诈警报不应该抛出异常")
    void sendFraudAlert_ShouldNotThrowException() {
        // Given
        Transaction transaction = createTransaction("TXN009", "ACC001", "ACC002", new BigDecimal("15000"));

        // When & Then
        assertDoesNotThrow(() -> fraudDetectionService.sendFraudAlert(transaction),
                "发送欺诈警报不应该抛出异常");
    }

    @Test
    @DisplayName("集成测试 - 完整的欺诈处理流程")
    void completeFlow_DetectAndHandleFraud_ShouldWorkCorrectly() {
        // Given
        Transaction transaction = createTransaction("TXN010", "SUSP003", "ACC002", new BigDecimal("8000"));

        // When
        boolean isFraudulent = fraudDetectionService.detectFraud(transaction);
        
        if (isFraudulent) {
            fraudDetectionService.handleFraudulentTransaction(transaction);
        }

        // Then
        assertTrue(isFraudulent, "交易应该被检测为欺诈");
        assertTrue(transaction.isFraudulent(), "交易应该被标记为欺诈");
        assertEquals("FLAGGED_FOR_REVIEW", transaction.getStatus(), "交易状态应该被设置为待审核");
    }

    @Test
    @DisplayName("集成测试 - 多个正常交易的批量检测")
    void detectFraud_MultipleNormalTransactions_ShouldAllPass() {
        // Given
        Transaction tx1 = createTransaction("TXN011", "ACC001", "ACC002", new BigDecimal("1000"));
        Transaction tx2 = createTransaction("TXN012", "ACC002", "ACC003", new BigDecimal("2000"));
        Transaction tx3 = createTransaction("TXN013", "ACC003", "ACC004", new BigDecimal("3000"));

        // When
        boolean result1 = fraudDetectionService.detectFraud(tx1);
        boolean result2 = fraudDetectionService.detectFraud(tx2);
        boolean result3 = fraudDetectionService.detectFraud(tx3);

        // Then
        assertFalse(result1, "第一个正常交易应该通过检测");
        assertFalse(result2, "第二个正常交易应该通过检测");
        assertFalse(result3, "第三个正常交易应该通过检测");
    }

    @Test
    @DisplayName("集成测试 - 配置加载验证")
    void configurationLoading_ShouldLoadCorrectValues() {
        // Given
        Transaction thresholdTransaction = createTransaction("TXN014", "ACC001", "ACC002", new BigDecimal("10000"));
        Transaction aboveThresholdTransaction = createTransaction("TXN015", "ACC001", "ACC002", new BigDecimal("10001"));
        Transaction suspiciousTransaction = createTransaction("TXN016", "SUSP001", "ACC002", new BigDecimal("1000"));

        // When & Then
        assertFalse(fraudDetectionService.detectFraud(thresholdTransaction), 
                "阈值配置应该正确加载");
        assertTrue(fraudDetectionService.detectFraud(aboveThresholdTransaction), 
                "阈值配置应该正确加载");
        assertTrue(fraudDetectionService.detectFraud(suspiciousTransaction), 
                "可疑账户配置应该正确加载");
    }

    private Transaction createTransaction(String transactionId, String accountId, String recipientAccountId, BigDecimal amount) {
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
}