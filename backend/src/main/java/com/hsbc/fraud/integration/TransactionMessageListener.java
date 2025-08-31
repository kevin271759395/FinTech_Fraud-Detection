package com.hsbc.fraud.integration;

import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class TransactionMessageListener {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionMessageListener.class);
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private MessageQueueService messageQueueService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @PostConstruct
    public void init() {
        messageQueueService.setTransactionMessageHandler(this::handleTransactionMessage);
        logger.info("Transaction message listener initialized");
    }
    
    public void handleTransactionMessage(String messageBody) {
        try {
            logger.info("Processing transaction message: {}", messageBody);
            Transaction transaction = parseTransactionFromMessage(messageBody);
            transactionService.processTransaction(transaction);
            logger.info("Transaction processed successfully from message queue: {}", transaction.getTransactionId());
        } catch (Exception e) {
            logger.error("Failed to process transaction message: {}", messageBody, e);
        }
    }
    
    private Transaction parseTransactionFromMessage(String messageBody) throws Exception {
        Transaction transaction = objectMapper.readValue(messageBody, Transaction.class);
        
        // 生成交易ID（如果没有提供）
        if (transaction.getTransactionId() == null || transaction.getTransactionId().isEmpty()) {
            transaction.setTransactionId(UUID.randomUUID().toString());
        }
        
        // 设置时间戳（如果没有提供）
        if (transaction.getTimestamp() == null) {
            transaction.setTimestamp(LocalDateTime.now());
        }
        
        return transaction;
    }
}