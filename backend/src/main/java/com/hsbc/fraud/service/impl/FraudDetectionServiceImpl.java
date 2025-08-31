package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.service.FraudDetectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class FraudDetectionServiceImpl implements FraudDetectionService {

    private static final Logger logger = LoggerFactory.getLogger(FraudDetectionServiceImpl.class);

    @Value("${fraud.detection.amount-threshold}")
    private double amountThreshold;

    @Value("${fraud.detection.suspicious-accounts}")
    private String suspiciousAccountsConfig;

    private Set<String> suspiciousAccounts;

    @PostConstruct
    public void init() {
        // 初始化可疑账户集合
        suspiciousAccounts = new HashSet<>(Arrays.asList(suspiciousAccountsConfig.split(",")));
        logger.info("Fraud detection service initialized with amount threshold: {}", amountThreshold);
        logger.info("Suspicious accounts loaded: {}", suspiciousAccounts.size());
    }

    @Override
    public boolean detectFraud(Transaction transaction) {
        logger.debug("Checking transaction {} for fraud", transaction.getTransactionId());
        
        // 规则1：检查交易金额是否超过阈值
        if (transaction.getAmount().compareTo(BigDecimal.valueOf(amountThreshold)) > 0) {
            logger.warn("Transaction {} exceeds amount threshold of {}", 
                        transaction.getTransactionId(), amountThreshold);
            return true;
        }

        // 规则2：检查交易是否来自可疑账户
        if (suspiciousAccounts.contains(transaction.getAccountId()) || 
            suspiciousAccounts.contains(transaction.getRecipientAccountId())) {
            logger.warn("Transaction {} involves suspicious account", transaction.getTransactionId());
            return true;
        }

        // 可以添加更多检测规则，如：
        // - 同一账户短时间内的高频交易
        // - 异常的交易时间
        // - 不寻常的地理位置
        
        logger.debug("Transaction {} passed fraud detection", transaction.getTransactionId());
        return false;
    }

    @Override
    public void handleFraudulentTransaction(Transaction transaction) {
        logger.info("Handling fraudulent transaction: {}", transaction.getTransactionId());
        
        // 标记交易为欺诈
        transaction.setFraudulent(true);
        transaction.setStatus("FLAGGED_FOR_REVIEW");
        
        // 记录欺诈事件
        logFraudEvent(transaction);
        
        // 发送欺诈通知
        sendFraudAlert(transaction);
        
        // 在实际系统中，可能还需要执行其他操作，如：
        // - 阻止交易完成
        // - 联系客户确认
        // - 更新风险评分
    }

    @Override
    public void sendFraudAlert(Transaction transaction) {
        // 在实际系统中，这里会集成消息服务，发送通知给相关人员或系统
        logger.info("Fraud alert sent for transaction: {} (Amount: {})",
                   transaction.getTransactionId(), transaction.getAmount());
        
        // 示例：模拟发送通知
        // notificationService.sendAlert("Fraud detected", transaction.toString());
    }

    private void logFraudEvent(Transaction transaction) {
        // 记录欺诈事件到日志系统
        logger.error("FRAUD_DETECTED: Transaction={}, Amount={}, From={}, To={}",
                    transaction.getTransactionId(),
                    transaction.getAmount(),
                    transaction.getAccountId(),
                    transaction.getRecipientAccountId());
        
        // 在实际系统中，这里会集成云原生日志服务
        // logService.logFraudEvent(transaction);
    }
}