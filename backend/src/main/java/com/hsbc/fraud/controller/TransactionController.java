package com.hsbc.fraud.controller;

import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.model.RiskReason;
import com.hsbc.fraud.service.RiskReasonService;
import com.hsbc.fraud.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transaction Management", description = "Operations pertaining to transactions in Fraud Detection System")
public class TransactionController {

    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);

    private final TransactionService transactionService;
    private final RiskReasonService riskreasonService;
    private static final Pattern LOG_INJECTION_PATTERN = Pattern.compile("[\r\n\t]");

    @Autowired
    public TransactionController(TransactionService transactionService, RiskReasonService riskreasonService) {
        this.transactionService = transactionService;
        this.riskreasonService = riskreasonService;
    }

    /**
     * 处理新的交易请求
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Process a new transaction", description = "Process a new transaction and detect fraud")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Transaction processed successfully"),
        @ApiResponse(responseCode = "403", description = "Transaction is fraudulent")
    })
    public ResponseEntity<Transaction> processTransaction(
            @Parameter(description = "Transaction object", required = true) @RequestBody Transaction transaction) {
        logger.info("Received transaction request");
        
        // 生成交易ID（如果没有提供）
        if (transaction.getTransactionId() == null || transaction.getTransactionId().isEmpty()) {
            transaction.setTransactionId(UUID.randomUUID().toString());
        }
        
        // 设置时间戳（如果没有提供）
        if (transaction.getTimestamp() == null) {
            transaction.setTimestamp(LocalDateTime.now());
        }
        
        // 处理交易
        Transaction processedTransaction = transactionService.processTransaction(transaction);
        
        // 根据交易状态返回相应的HTTP状态码
        if (processedTransaction.isFraudulent()) {
            return new ResponseEntity<>(processedTransaction, HttpStatus.FORBIDDEN);
        } else {
            return new ResponseEntity<>(processedTransaction, HttpStatus.CREATED);
        }
    }
    public static class FraudulentTransactionWithReason {
        public Transaction transaction;
        public List<RiskReason> reasons;
    }
    /**
     * 根据交易ID获取交易详情
     */
    @GetMapping("/{transactionId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get transaction by ID", description = "Retrieve a transaction by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transaction found"),
        @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<FraudulentTransactionWithReason> getTransactionById(
            @Parameter(description = "Transaction ID", required = true) @PathVariable String transactionId) {
        logger.info("Request to get transaction by ID: {}", transactionId);
        
        Transaction transaction = transactionService.getTransactionById(transactionId);
        if (transaction == null) {
            logger.warn("Transaction not found: {}", transactionId);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        List<RiskReason> reasons = null;
        if (transaction.isFraudulent()) {
            reasons = riskreasonService.getRiskReasonsByTransactionId(transaction.getId());
        }
        FraudulentTransactionWithReason result = new FraudulentTransactionWithReason();
        result.transaction = transaction;
        result.reasons = reasons;
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    /**
     * 获取指定账户的所有交易
     */
    @GetMapping("/account/{accountId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get transactions by account ID", description = "Retrieve all transactions for a specific account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transactions found")
    })
    public ResponseEntity<List<Transaction>> getTransactionsByAccountId(
            @Parameter(description = "Account ID", required = true) @PathVariable String accountId) {
        logger.info("Request to get transactions for account: {}", accountId);
        
        List<Transaction> transactions = transactionService.getTransactionsByAccountId(accountId);
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }

    /**
     * 获取指定时间范围内的交易
     */
    @GetMapping("/time-range")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get transactions by time range", description = "Retrieve transactions within a specific time range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transactions found")
    })
    public ResponseEntity<List<Transaction>> getTransactionsByTimeRange(
            @Parameter(description = "Start time", required = true) @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @Parameter(description = "End time", required = true) @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        
        logger.info("Request to get transactions between {} and {}", start, end);
        
        List<Transaction> transactions = transactionService.getTransactionsByTimeRange(start, end);
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }

    /**
     * 获取所有欺诈交易
     */
    @GetMapping("/fraudulent")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get all fraudulent transactions", description = "Retrieve all transactions marked as fraudulent")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Fraudulent transactions found")
    })
    public ResponseEntity<List<Transaction>> getFraudulentTransactions() {
        logger.info("Request to get all fraudulent transactions");
        
        List<Transaction> fraudulentTransactions = transactionService.getFraudulentTransactions();
        return new ResponseEntity<>(fraudulentTransactions, HttpStatus.OK);
    }

    /**
     * 分页获取指定账户的交易
     */
    @GetMapping("/account/{accountId}/paged")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get transactions by account ID with pagination")
    public ResponseEntity<Page<Transaction>> getTransactionsByAccountIdPaged(
            @PathVariable String accountId, Pageable pageable) {
        logger.info("Request to get paged transactions for account: {}", sanitizeInput(accountId));
        Page<Transaction> transactions = transactionService.getTransactionsByAccountId(accountId, pageable);
        return ResponseEntity.ok(transactions);
    }

    /**
     * 分页获取欺诈交易
     */
    @GetMapping("/fraudulent/paged")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get fraudulent transactions with pagination")
    public ResponseEntity<Page<Transaction>> getFraudulentTransactionsPaged(Pageable pageable) {
        logger.info("Request to get paged fraudulent transactions");
        Page<Transaction> transactions = transactionService.getFraudulentTransactions(pageable);
        return ResponseEntity.ok(transactions);
    }

    /**
     * 异步处理交易
     */
    @PostMapping("/async")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Process transaction asynchronously")
    public ResponseEntity<String> processTransactionAsync(@RequestBody Transaction transaction) {
        logger.info("Received async transaction request");
        
        if (transaction.getTransactionId() == null || transaction.getTransactionId().isEmpty()) {
            transaction.setTransactionId(UUID.randomUUID().toString());
        }
        
        CompletableFuture<Transaction> future = transactionService.processTransactionAsync(transaction);
        return ResponseEntity.accepted().body("Transaction processing started: " + transaction.getTransactionId());
    }

    private String sanitizeInput(String input) {
        if (input == null) return null;
        return LOG_INJECTION_PATTERN.matcher(input).replaceAll("_");
    }

}