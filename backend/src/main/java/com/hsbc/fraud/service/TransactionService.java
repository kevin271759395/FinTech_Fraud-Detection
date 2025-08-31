package com.hsbc.fraud.service;

import com.hsbc.fraud.model.RiskReason;
import com.hsbc.fraud.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface TransactionService {

    /**
     * 处理新的交易
     * @param transaction 要处理的交易
     * @return 处理后的交易
     */
    Transaction processTransaction(Transaction transaction);

    /**
     * 根据交易ID获取交易
     * @param transactionId 交易ID
     * @return 交易对象
     */
    Transaction getTransactionById(String transactionId);

    /**
     * 获取指定账户的所有交易
     * @param accountId 账户ID
     * @return 交易列表
     */
    List<Transaction> getTransactionsByAccountId(String accountId);

    /**
     * 分页获取指定账户的交易
     * @param accountId 账户ID
     * @param pageable 分页参数
     * @return 分页交易列表
     */
    Page<Transaction> getTransactionsByAccountId(String accountId, Pageable pageable);

    /**
     * 获取指定时间范围内的交易
     * @param start 开始时间
     * @param end 结束时间
     * @return 交易列表
     */
    List<Transaction> getTransactionsByTimeRange(LocalDateTime start, LocalDateTime end);

    /**
     * 分页获取指定时间范围内的交易
     * @param start 开始时间
     * @param end 结束时间
     * @param pageable 分页参数
     * @return 分页交易列表
     */
    Page<Transaction> getTransactionsByTimeRange(LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * 获取所有欺诈交易
     * @return 欺诈交易列表
     */
    List<Transaction> getFraudulentTransactions();

    /**
     * 分页获取欺诈交易
     * @param pageable 分页参数
     * @return 分页欺诈交易列表
     */
    Page<Transaction> getFraudulentTransactions(Pageable pageable);

    /**
     * 异步处理交易（非关键路径）
     * @param transaction 要处理的交易
     * @return 异步处理结果
     */
    CompletableFuture<Transaction> processTransactionAsync(Transaction transaction);

    /**
     * 异步记录交易日志
     * @param transactionId 交易ID
     * @param message 日志消息
     * @return 异步处理结果
     */
    CompletableFuture<Void> logTransactionAsync(String transactionId, String message);

}