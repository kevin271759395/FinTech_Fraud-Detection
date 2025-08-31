package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.repository.TransactionRepository;
import com.hsbc.fraud.service.FraudDetectionService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doAnswer;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionServiceImpl Unit Tests")
public class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private FraudDetectionService fraudDetectionService;

    @Mock
    private Counter transactionProcessedCounter;

    @Mock
    private Counter fraudulentTransactionCounter;

    @Mock
    private Counter normalTransactionCounter;

    @Mock
    private Timer transactionProcessingTimer;

    @Mock
    private Timer databaseOperationTimer;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Transaction normalTransaction;
    private Transaction fraudulentTransaction;

    @BeforeEach
    void setUp() {
        normalTransaction = createTransaction("TXN001", "ACC001", "ACC002", new BigDecimal("5000"));
        fraudulentTransaction = createTransaction("TXN002", "ACC001", "ACC002", new BigDecimal("15000"));
        
        // Timer mocks will be handled in individual tests if needed
    }

    @Test
    @DisplayName("处理正常交易应该设置为已批准状态")
    void processTransaction_NormalTransaction_ShouldSetApprovedStatus() {
        // Given
        when(fraudDetectionService.detectFraud(normalTransaction)).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(normalTransaction);

        // When
        Transaction result = transactionService.processTransaction(normalTransaction);

        // Then
        assertEquals("APPROVED", result.getStatus());
        assertFalse(result.isFraudulent());
        verify(fraudDetectionService).detectFraud(normalTransaction);
        verify(fraudDetectionService, never()).handleFraudulentTransaction(any());
        verify(transactionRepository).save(normalTransaction);
    }

    @Test
    @DisplayName("处理欺诈交易应该调用欺诈处理方法")
    void processTransaction_FraudulentTransaction_ShouldHandleFraud() {
        // Given
        when(fraudDetectionService.detectFraud(fraudulentTransaction)).thenReturn(true);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(fraudulentTransaction);

        // When
        Transaction result = transactionService.processTransaction(fraudulentTransaction);

        // Then
        verify(fraudDetectionService).detectFraud(fraudulentTransaction);
        verify(fraudDetectionService).handleFraudulentTransaction(fraudulentTransaction);
        verify(transactionRepository).save(fraudulentTransaction);
        assertNotNull(result);
    }

    @Test
    @DisplayName("根据交易ID获取交易")
    void getTransactionById_ShouldReturnTransaction() {
        // Given
        String transactionId = "TXN001";
        when(transactionRepository.findByTransactionId(transactionId)).thenReturn(normalTransaction);

        // When
        Transaction result = transactionService.getTransactionById(transactionId);

        // Then
        assertEquals(normalTransaction, result);
        verify(transactionRepository).findByTransactionId(transactionId);
    }

    @Test
    @DisplayName("根据不存在的交易ID获取交易应该返回null")
    void getTransactionById_NonExistentId_ShouldReturnNull() {
        // Given
        String transactionId = "NON_EXISTENT";
        when(transactionRepository.findByTransactionId(transactionId)).thenReturn(null);

        // When
        Transaction result = transactionService.getTransactionById(transactionId);

        // Then
        assertNull(result);
        verify(transactionRepository).findByTransactionId(transactionId);
    }

    @Test
    @DisplayName("根据账户ID获取交易列表")
    void getTransactionsByAccountId_ShouldReturnTransactionList() {
        // Given
        String accountId = "ACC001";
        List<Transaction> expectedTransactions = Arrays.asList(normalTransaction, fraudulentTransaction);
        when(transactionRepository.findByAccountId(accountId)).thenReturn(expectedTransactions);

        // When
        List<Transaction> result = transactionService.getTransactionsByAccountId(accountId);

        // Then
        assertEquals(expectedTransactions, result);
        assertEquals(2, result.size());
        verify(transactionRepository).findByAccountId(accountId);
    }

    @Test
    @DisplayName("根据时间范围获取交易列表")
    void getTransactionsByTimeRange_ShouldReturnTransactionList() {
        // Given
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();
        List<Transaction> expectedTransactions = Arrays.asList(normalTransaction);
        when(transactionRepository.findByTimestampBetween(start, end)).thenReturn(expectedTransactions);

        // When
        List<Transaction> result = transactionService.getTransactionsByTimeRange(start, end);

        // Then
        assertEquals(expectedTransactions, result);
        assertEquals(1, result.size());
        verify(transactionRepository).findByTimestampBetween(start, end);
    }

    @Test
    @DisplayName("获取所有欺诈交易")
    void getFraudulentTransactions_ShouldReturnFraudulentTransactionList() {
        // Given
        fraudulentTransaction.setFraudulent(true);
        List<Transaction> expectedTransactions = Arrays.asList(fraudulentTransaction);
        when(transactionRepository.findByIsFraudulent(true)).thenReturn(expectedTransactions);

        // When
        List<Transaction> result = transactionService.getFraudulentTransactions();

        // Then
        assertEquals(expectedTransactions, result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isFraudulent());
        verify(transactionRepository).findByIsFraudulent(true);
    }

    @Test
    @DisplayName("处理交易时repository抛出异常应该传播异常")
    void processTransaction_RepositoryThrowsException_ShouldPropagateException() {
        // Given
        when(fraudDetectionService.detectFraud(normalTransaction)).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> transactionService.processTransaction(normalTransaction));
        verify(fraudDetectionService).detectFraud(normalTransaction);
        verify(transactionRepository).save(normalTransaction);
    }

    @Test
    @DisplayName("欺诈检测服务抛出异常应该传播异常")
    void processTransaction_FraudDetectionThrowsException_ShouldPropagateException() {
        // Given
        when(fraudDetectionService.detectFraud(normalTransaction)).thenThrow(new RuntimeException("Fraud detection error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> transactionService.processTransaction(normalTransaction));
        verify(fraudDetectionService).detectFraud(normalTransaction);
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("处理null交易应该抛出异常")
    void processTransaction_NullTransaction_ShouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () -> transactionService.processTransaction(null));
        verify(fraudDetectionService, never()).detectFraud(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("分页获取账户交易应该返回分页结果")
    void getTransactionsByAccountIdPaged_ShouldReturnPagedResult() {
        String accountId = "ACC001";
        Pageable pageable = PageRequest.of(0, 10);
        List<Transaction> transactions = Arrays.asList(normalTransaction);
        Page<Transaction> expectedPage = new PageImpl<>(transactions, pageable, 1);
        when(transactionRepository.findByAccountId(accountId, pageable)).thenReturn(expectedPage);

        Page<Transaction> result = transactionService.getTransactionsByAccountId(accountId, pageable);

        assertEquals(expectedPage, result);
        assertEquals(1, result.getTotalElements());
        verify(transactionRepository).findByAccountId(accountId, pageable);
    }

    @Test
    @DisplayName("分页获取欺诈交易应该返回分页结果")
    void getFraudulentTransactionsPaged_ShouldReturnPagedResult() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Transaction> transactions = Arrays.asList(fraudulentTransaction);
        Page<Transaction> expectedPage = new PageImpl<>(transactions, pageable, 1);
        when(transactionRepository.findByIsFraudulent(true, pageable)).thenReturn(expectedPage);

        Page<Transaction> result = transactionService.getFraudulentTransactions(pageable);

        assertEquals(expectedPage, result);
        verify(transactionRepository).findByIsFraudulent(true, pageable);
    }

    @Test
    @DisplayName("异步处理交易应该返回CompletableFuture")
    void processTransactionAsync_ShouldReturnCompletableFuture() throws Exception {
        when(fraudDetectionService.detectFraud(normalTransaction)).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(normalTransaction);

        CompletableFuture<Transaction> future = transactionService.processTransactionAsync(normalTransaction);
        Transaction result = future.get();

        assertNotNull(result);
        assertEquals("APPROVED", result.getStatus());
    }

    @Test
    @DisplayName("异步日志记录应该返回CompletableFuture")
    void logTransactionAsync_ShouldReturnCompletableFuture() throws Exception {
        CompletableFuture<Void> future = transactionService.logTransactionAsync("TXN001", "Test message");
        
        assertDoesNotThrow(() -> future.get());
        future.get(); // This returns null for CompletableFuture<Void>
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