package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FraudDetectionServiceImpl Unit Tests")
public class FraudDetectionServiceImplTest {

    @InjectMocks
    private FraudDetectionServiceImpl fraudDetectionService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(fraudDetectionService, "amountThreshold", 10000.0);
        ReflectionTestUtils.setField(fraudDetectionService, "suspiciousAccountsConfig", "SUSP001,SUSP002,SUSP003");
        fraudDetectionService.init();
    }

    @Test
    @DisplayName("正常交易应该通过欺诈检测")
    void detectFraud_NormalTransaction_ShouldReturnFalse() {
        Transaction transaction = createTransaction("TXN001", "ACC001", "ACC002", new BigDecimal("5000"));

        boolean result = fraudDetectionService.detectFraud(transaction);

        assertFalse(result);
    }

    @Test
    @DisplayName("高金额交易应该被检测为欺诈")
    void detectFraud_HighAmountTransaction_ShouldReturnTrue() {
        Transaction transaction = createTransaction("TXN002", "ACC001", "ACC002", new BigDecimal("15000"));

        boolean result = fraudDetectionService.detectFraud(transaction);

        assertTrue(result);
    }

    @Test
    @DisplayName("涉及可疑发送账户的交易应该被检测为欺诈")
    void detectFraud_SuspiciousSenderAccount_ShouldReturnTrue() {
        Transaction transaction = createTransaction("TXN003", "SUSP001", "ACC002", new BigDecimal("5000"));

        boolean result = fraudDetectionService.detectFraud(transaction);

        assertTrue(result);
    }

    @Test
    @DisplayName("涉及可疑接收账户的交易应该被检测为欺诈")
    void detectFraud_SuspiciousRecipientAccount_ShouldReturnTrue() {
        Transaction transaction = createTransaction("TXN004", "ACC001", "SUSP002", new BigDecimal("5000"));

        boolean result = fraudDetectionService.detectFraud(transaction);

        assertTrue(result);
    }

    @Test
    @DisplayName("处理欺诈交易应该设置正确的状态")
    void handleFraudulentTransaction_ShouldSetCorrectStatus() {
        Transaction transaction = createTransaction("TXN005", "ACC001", "ACC002", new BigDecimal("15000"));

        fraudDetectionService.handleFraudulentTransaction(transaction);

        assertTrue(transaction.isFraudulent());
        assertEquals("FLAGGED_FOR_REVIEW", transaction.getStatus());
    }

    @Test
    @DisplayName("边界值测试 - 等于阈值的交易应该通过")
    void detectFraud_AmountEqualToThreshold_ShouldReturnFalse() {
        Transaction transaction = createTransaction("TXN006", "ACC001", "ACC002", new BigDecimal("10000"));

        boolean result = fraudDetectionService.detectFraud(transaction);

        assertFalse(result);
    }

    @Test
    @DisplayName("边界值测试 - 超过阈值1分钱的交易应该被检测")
    void detectFraud_AmountJustOverThreshold_ShouldReturnTrue() {
        Transaction transaction = createTransaction("TXN007", "ACC001", "ACC002", new BigDecimal("10000.01"));

        boolean result = fraudDetectionService.detectFraud(transaction);

        assertTrue(result);
    }

    @Test
    @DisplayName("多重欺诈条件的交易应该被检测")
    void detectFraud_MultipleConditions_ShouldReturnTrue() {
        Transaction transaction = createTransaction("TXN008", "SUSP001", "SUSP002", new BigDecimal("15000"));

        boolean result = fraudDetectionService.detectFraud(transaction);

        assertTrue(result);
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