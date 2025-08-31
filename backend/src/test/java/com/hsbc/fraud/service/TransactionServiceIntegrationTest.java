package com.hsbc.fraud.service;

import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "fraud.detection.amount-threshold=10000.0",
    "fraud.detection.suspicious-accounts=SUSP001,SUSP002,SUSP003"
})
@Transactional
@DisplayName("TransactionService Integration Tests")
public class TransactionServiceIntegrationTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        // 清理测试数据
        transactionRepository.deleteAll();
    }

    @Test
    @DisplayName("处理正常交易应该成功保存并设置为已批准状态")
    void processTransaction_NormalTransaction_ShouldSaveAndApprove() {
        // Given
        Transaction transaction = createTransaction("TXN001", "ACC001", "ACC002", new BigDecimal("5000"));

        // When
        Transaction result = transactionService.processTransaction(transaction);

        // Then
        assertNotNull(result);
        assertEquals("APPROVED", result.getStatus());
        assertFalse(result.isFraudulent());
        
        // 验证数据库中的记录
        Transaction savedTransaction = transactionRepository.findByTransactionId("TXN001");
        assertNotNull(savedTransaction);
        assertEquals("APPROVED", savedTransaction.getStatus());
        assertFalse(savedTransaction.isFraudulent());
    }

    @Test
    @DisplayName("处理高金额交易应该标记为欺诈")
    void processTransaction_HighAmountTransaction_ShouldMarkAsFraudulent() {
        // Given
        Transaction transaction = createTransaction("TXN002", "ACC001", "ACC002", new BigDecimal("15000"));

        // When
        Transaction result = transactionService.processTransaction(transaction);

        // Then
        assertNotNull(result);
        assertTrue(result.isFraudulent());
        assertEquals("FLAGGED_FOR_REVIEW", result.getStatus());
        
        // 验证数据库中的记录
        Transaction savedTransaction = transactionRepository.findByTransactionId("TXN002");
        assertNotNull(savedTransaction);
        assertTrue(savedTransaction.isFraudulent());
        assertEquals("FLAGGED_FOR_REVIEW", savedTransaction.getStatus());
    }

    @Test
    @DisplayName("处理涉及可疑账户的交易应该标记为欺诈")
    void processTransaction_SuspiciousAccountTransaction_ShouldMarkAsFraudulent() {
        // Given
        Transaction transaction = createTransaction("TXN003", "SUSP001", "ACC002", new BigDecimal("5000"));

        // When
        Transaction result = transactionService.processTransaction(transaction);

        // Then
        assertNotNull(result);
        assertTrue(result.isFraudulent());
        assertEquals("FLAGGED_FOR_REVIEW", result.getStatus());
    }

    @Test
    @DisplayName("根据账户ID获取交易应该返回正确的交易列表")
    void getTransactionsByAccountId_ShouldReturnCorrectTransactions() {
        // Given
        Transaction tx1 = createTransaction("TXN004", "ACC001", "ACC002", new BigDecimal("1000"));
        Transaction tx2 = createTransaction("TXN005", "ACC001", "ACC003", new BigDecimal("2000"));
        Transaction tx3 = createTransaction("TXN006", "ACC002", "ACC001", new BigDecimal("3000"));
        
        transactionService.processTransaction(tx1);
        transactionService.processTransaction(tx2);
        transactionService.processTransaction(tx3);

        // When
        List<Transaction> result = transactionService.getTransactionsByAccountId("ACC001");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(tx -> "ACC001".equals(tx.getAccountId())));
    }

    @Test
    @DisplayName("根据时间范围获取交易应该返回正确的交易列表")
    void getTransactionsByTimeRange_ShouldReturnCorrectTransactions() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusHours(1);
        LocalDateTime end = now.plusHours(1);
        
        Transaction tx1 = createTransaction("TXN007", "ACC001", "ACC002", new BigDecimal("1000"));
        tx1.setTimestamp(now.minusMinutes(30)); // 在范围内
        
        Transaction tx2 = createTransaction("TXN008", "ACC001", "ACC002", new BigDecimal("2000"));
        tx2.setTimestamp(now.minusHours(2)); // 在范围外
        
        transactionService.processTransaction(tx1);
        transactionService.processTransaction(tx2);

        // When
        List<Transaction> result = transactionService.getTransactionsByTimeRange(start, end);

        // Then
        assertEquals(1, result.size());
        assertEquals("TXN007", result.get(0).getTransactionId());
    }

    @Test
    @DisplayName("获取欺诈交易应该只返回被标记为欺诈的交易")
    void getFraudulentTransactions_ShouldReturnOnlyFraudulentTransactions() {
        // Given
        Transaction normalTx = createTransaction("TXN009", "ACC001", "ACC002", new BigDecimal("1000"));
        Transaction fraudTx1 = createTransaction("TXN010", "ACC001", "ACC002", new BigDecimal("15000"));
        Transaction fraudTx2 = createTransaction("TXN011", "SUSP001", "ACC002", new BigDecimal("5000"));
        
        transactionService.processTransaction(normalTx);
        transactionService.processTransaction(fraudTx1);
        transactionService.processTransaction(fraudTx2);

        // When
        List<Transaction> result = transactionService.getFraudulentTransactions();

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(Transaction::isFraudulent));
    }

    @Test
    @DisplayName("根据交易ID获取交易应该返回正确的交易")
    void getTransactionById_ShouldReturnCorrectTransaction() {
        // Given
        Transaction transaction = createTransaction("TXN012", "ACC001", "ACC002", new BigDecimal("5000"));
        transactionService.processTransaction(transaction);

        // When
        Transaction result = transactionService.getTransactionById("TXN012");

        // Then
        assertNotNull(result);
        assertEquals("TXN012", result.getTransactionId());
        assertEquals("ACC001", result.getAccountId());
        assertEquals("ACC002", result.getRecipientAccountId());
        assertEquals(new BigDecimal("5000"), result.getAmount());
    }

    @Test
    @DisplayName("根据不存在的交易ID获取交易应该返回null")
    void getTransactionById_NonExistentId_ShouldReturnNull() {
        // When
        Transaction result = transactionService.getTransactionById("NON_EXISTENT");

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("批量处理交易应该正确处理所有交易")
    void processMultipleTransactions_ShouldHandleAllCorrectly() {
        // Given
        Transaction normalTx1 = createTransaction("TXN013", "ACC001", "ACC002", new BigDecimal("1000"));
        Transaction normalTx2 = createTransaction("TXN014", "ACC002", "ACC003", new BigDecimal("2000"));
        Transaction fraudTx = createTransaction("TXN015", "ACC001", "ACC002", new BigDecimal("15000"));

        // When
        transactionService.processTransaction(normalTx1);
        transactionService.processTransaction(normalTx2);
        transactionService.processTransaction(fraudTx);

        // Then
        List<Transaction> allTransactions = transactionRepository.findAll();
        assertEquals(3, allTransactions.size());
        
        long approvedCount = allTransactions.stream()
                .mapToLong(tx -> "APPROVED".equals(tx.getStatus()) ? 1 : 0)
                .sum();
        long fraudCount = allTransactions.stream()
                .mapToLong(tx -> tx.isFraudulent() ? 1 : 0)
                .sum();
        
        assertEquals(2, approvedCount);
        assertEquals(1, fraudCount);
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