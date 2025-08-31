package com.hsbc.fraud.integration;

import com.aliyun.openservices.log.Client;
import com.aliyun.openservices.log.common.LogContent;
import com.aliyun.openservices.log.common.LogItem;
import com.aliyun.openservices.log.exception.LogException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class AlibabaLogService {

    private static final Logger logger = LoggerFactory.getLogger(AlibabaLogService.class);

    @Value("${aliyun.log.endpoint}")
    private String endpoint;

    @Value("${aliyun.log.access-key}")
    private String accessKey;

    @Value("${aliyun.log.secret-key}")
    private String secretKey;

    @Value("${aliyun.log.project}")
    private String project;

    @Value("${aliyun.log.logstore}")
    private String logstore;

    private Client logClient;

    @PostConstruct
    public void init() {
        try {
            // 初始化日志客户端
            logClient = new Client(endpoint, accessKey, secretKey);
            logger.info("Alibaba Cloud Log Service client initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize Alibaba Cloud Log Service client", e);
        }
    }

    /**
     * 记录欺诈事件日志
     * @param transactionId 交易ID
     * @param accountId 账户ID
     * @param amount 交易金额
     * @param message 日志消息
     */
    public void logFraudEvent(String transactionId, String accountId, String amount, String message) {
        try {
            List<LogItem> logItems = new ArrayList<>();
            LogItem logItem = new LogItem((int) (new Date().getTime() / 1000));
            
            logItem.PushBack("event_type", "FRAUD_DETECTED");
            logItem.PushBack("transaction_id", transactionId);
            logItem.PushBack("account_id", accountId);
            logItem.PushBack("amount", amount);
            logItem.PushBack("message", message);
            logItem.PushBack("timestamp", String.valueOf(System.currentTimeMillis()));
            
            logItems.add(logItem);
            
            // 发送日志到阿里云日志服务
            logClient.PutLogs(project, logstore, "fraud-detection", logItems, "");
            logger.info("Fraud event logged to Alibaba Cloud Log Service: {}", transactionId);
        } catch (LogException e) {
            logger.error("Failed to log fraud event: {}", transactionId, e);
        }
    }

    /**
     * 记录普通交易日志
     * @param transactionId 交易ID
     * @param status 交易状态
     * @param message 日志消息
     */
    public void logTransactionEvent(String transactionId, String status, String message) {
        try {
            List<LogItem> logItems = new ArrayList<>();
            LogItem logItem = new LogItem((int) (new Date().getTime() / 1000));
            
            logItem.PushBack("event_type", "TRANSACTION_PROCESSED");
            logItem.PushBack("transaction_id", transactionId);
            logItem.PushBack("status", status);
            logItem.PushBack("message", message);
            logItem.PushBack("timestamp", String.valueOf(System.currentTimeMillis()));
            
            logItems.add(logItem);
            
            // 发送日志到阿里云日志服务
            logClient.PutLogs(project, logstore, "fraud-detection", logItems, "");
            logger.debug("Transaction event logged to Alibaba Cloud Log Service: {}", transactionId);
        } catch (LogException e) {
            logger.error("Failed to log transaction event: {}", transactionId, e);
        }
    }
}