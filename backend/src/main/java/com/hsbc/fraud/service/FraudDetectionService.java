package com.hsbc.fraud.service;

import com.hsbc.fraud.model.Transaction;

public interface FraudDetectionService {

    /**
     * 检测交易是否存在欺诈风险
     * @param transaction 要检测的交易
     * @return 是否为欺诈交易
     */
    boolean detectFraud(Transaction transaction);

    /**
     * 处理检测到的欺诈交易
     * @param transaction 欺诈交易
     */
    void handleFraudulentTransaction(Transaction transaction);

    /**
     * 发送欺诈通知
     * @param transaction 欺诈交易
     */
    void sendFraudAlert(Transaction transaction);
}