package com.hsbc.fraud.simulation;

import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.service.TransactionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "fraud.detection.amount-threshold=10000.0",
    "fraud.detection.suspicious-accounts=SUSP001,SUSP002,SUSP003"
})
@DisplayName("Fraud Simulation Tests")
public class FraudSimulationTest {

    @Autowired
    private TransactionService transactionService;

    @Test
    @DisplayName("模拟高金额欺诈交易检测")
    void simulateHighAmountFraud() {
        List<Transaction> fraudulentTransactions = new ArrayList<>();
        
        for (int i = 1; i <= 5; i++) {
            Transaction transaction = createTransaction(
                "FRAUD_HIGH_" + i, 
                "ACC001", 
                "ACC002", 
                new BigDecimal(String.valueOf(10000 + i * 1000))
            );
            
            Transaction result = transactionService.processTransaction(transaction);
            
            assertTrue(result.isFraudulent(), "High amount transaction should be flagged as fraudulent");
            assertEquals("FLAGGED_FOR_REVIEW", result.getStatus());
            fraudulentTransactions.add(result);
        }
        
        assertEquals(5, fraudulentTransactions.size());
    }

    @Test
    @DisplayName("模拟可疑账户欺诈交易检测")
    void simulateSuspiciousAccountFraud() {
        String[] suspiciousAccounts = {"SUSP001", "SUSP002", "SUSP003"};
        List<Transaction> fraudulentTransactions = new ArrayList<>();
        
        for (String suspiciousAccount : suspiciousAccounts) {
            Transaction senderFraud = createTransaction(
                "FRAUD_SENDER_" + suspiciousAccount, 
                suspiciousAccount, 
                "ACC002", 
                new BigDecimal("5000")
            );
            
            Transaction senderResult = transactionService.processTransaction(senderFraud);
            assertTrue(senderResult.isFraudulent());
            fraudulentTransactions.add(senderResult);
            
            Transaction recipientFraud = createTransaction(
                "FRAUD_RECIPIENT_" + suspiciousAccount, 
                "ACC001", 
                suspiciousAccount, 
                new BigDecimal("5000")
            );
            
            Transaction recipientResult = transactionService.processTransaction(recipientFraud);
            assertTrue(recipientResult.isFraudulent());
            fraudulentTransactions.add(recipientResult);
        }
        
        assertEquals(6, fraudulentTransactions.size());
    }

    @Test
    @DisplayName("模拟边界值测试")
    void simulateBoundaryValueTests() {
        Transaction thresholdTx = createTransaction("THRESHOLD_001", "ACC001", "ACC002", new BigDecimal("10000"));
        Transaction thresholdResult = transactionService.processTransaction(thresholdTx);
        assertFalse(thresholdResult.isFraudulent(), "Transaction equal to threshold should not be fraudulent");
        
        Transaction overThresholdTx = createTransaction("OVER_001", "ACC001", "ACC002", new BigDecimal("10000.01"));
        Transaction overThresholdResult = transactionService.processTransaction(overThresholdTx);
        assertTrue(overThresholdResult.isFraudulent(), "Transaction over threshold should be fraudulent");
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