package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.repository.TransactionRepository;
import com.hsbc.fraud.service.FraudDetectionService;
import com.hsbc.fraud.service.TransactionService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final FraudDetectionService fraudDetectionService;
    private final Counter transactionProcessedCounter;
    private final Counter fraudulentTransactionCounter;
    private final Counter normalTransactionCounter;
    private final Timer transactionProcessingTimer;
    private final Timer databaseOperationTimer;
    private static final Pattern LOG_INJECTION_PATTERN = Pattern.compile("[\r\n\t]");

    @Autowired
    public TransactionServiceImpl(TransactionRepository transactionRepository, 
                                FraudDetectionService fraudDetectionService,
                                Counter transactionProcessedCounter,
                                Counter fraudulentTransactionCounter,
                                Counter normalTransactionCounter,
                                Timer transactionProcessingTimer,
                                Timer databaseOperationTimer) {
        this.transactionRepository = transactionRepository;
        this.fraudDetectionService = fraudDetectionService;
        this.transactionProcessedCounter = transactionProcessedCounter;
        this.fraudulentTransactionCounter = fraudulentTransactionCounter;
        this.normalTransactionCounter = normalTransactionCounter;
        this.transactionProcessingTimer = transactionProcessingTimer;
        this.databaseOperationTimer = databaseOperationTimer;
    }

    @Override
    public Transaction processTransaction(Transaction transaction) {
        try {
            return transactionProcessingTimer.recordCallable(() -> {
                logger.info("Processing transaction: {}", transaction.getTransactionId());
                
                // 检测是否存在欺诈
                boolean isFraudulent = fraudDetectionService.detectFraud(transaction);
                
                if (isFraudulent) {
                    // 处理欺诈交易
                    fraudDetectionService.handleFraudulentTransaction(transaction);
                    fraudulentTransactionCounter.increment();
                } else {
                    // 正常交易处理
                    transaction.setStatus("APPROVED");
                    logger.debug("Transaction {} approved", transaction.getTransactionId());
                    normalTransactionCounter.increment();
                }
                
                // 保存交易记录
                Transaction savedTransaction = databaseOperationTimer.recordCallable(() -> 
                    transactionRepository.save(transaction));
                
                transactionProcessedCounter.increment();
                logger.info("Transaction {} processed and saved with status: {}", 
                           savedTransaction.getTransactionId(), savedTransaction.getStatus());
                
                return savedTransaction;
            });
        } catch (Exception e) {
            throw new RuntimeException("Error processing transaction", e);
        }
    }

    @Override
    public Transaction getTransactionById(String transactionId) {
        logger.debug("Retrieving transaction by ID: {}", transactionId);
        return databaseOperationTimer.record(() -> 
            transactionRepository.findByTransactionId(transactionId));
    }

    @Override
    public List<Transaction> getTransactionsByAccountId(String accountId) {
        logger.debug("Retrieving transactions for account: {}", accountId);
        return transactionRepository.findByAccountId(accountId);
    }

    @Override
    public List<Transaction> getTransactionsByTimeRange(LocalDateTime start, LocalDateTime end) {
        logger.debug("Retrieving transactions between {} and {}", start, end);
        return transactionRepository.findByTimestampBetween(start, end);
    }

    @Override
    public List<Transaction> getFraudulentTransactions() {
        logger.debug("Retrieving all fraudulent transactions");
        return transactionRepository.findByIsFraudulent(true);
    }

    @Override
    public Page<Transaction> getTransactionsByAccountId(String accountId, Pageable pageable) {
        logger.debug("Retrieving transactions for account: {} with pagination", sanitizeInput(accountId));
        return transactionRepository.findByAccountId(accountId, pageable);
    }

    @Override
    public Page<Transaction> getTransactionsByTimeRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        logger.debug("Retrieving transactions between {} and {} with pagination", start, end);
        return transactionRepository.findByTimestampBetween(start, end, pageable);
    }

    @Override
    public Page<Transaction> getFraudulentTransactions(Pageable pageable) {
        logger.debug("Retrieving fraudulent transactions with pagination");
        return transactionRepository.findByIsFraudulent(true, pageable);
    }

    @Override
    @Async
    public CompletableFuture<Transaction> processTransactionAsync(Transaction transaction) {
        logger.info("Processing transaction asynchronously: {}", sanitizeInput(transaction.getTransactionId()));
        Transaction result = processTransaction(transaction);
        return CompletableFuture.completedFuture(result);
    }

    @Override
    @Async
    public CompletableFuture<Void> logTransactionAsync(String transactionId, String message) {
        logger.info("Transaction log: {} - {}", sanitizeInput(transactionId), sanitizeInput(message));
        return CompletableFuture.completedFuture(null);
    }

    private String sanitizeInput(String input) {
        if (input == null) return null;
        return LOG_INJECTION_PATTERN.matcher(input).replaceAll("_");
    }
}