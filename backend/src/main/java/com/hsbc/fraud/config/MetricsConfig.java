package com.hsbc.fraud.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 监控指标配置类
 * 配置自定义的业务监控指标
 */
@Configuration
public class MetricsConfig {

    /**
     * 交易处理计数器
     */
    @Bean
    public Counter transactionProcessedCounter(MeterRegistry meterRegistry) {
        return Counter.builder("fraud.transactions.processed")
                .description("Total number of transactions processed")
                .tag("type", "all")
                .register(meterRegistry);
    }

    /**
     * 欺诈交易计数器
     */
    @Bean
    public Counter fraudulentTransactionCounter(MeterRegistry meterRegistry) {
        return Counter.builder("fraud.transactions.fraudulent")
                .description("Total number of fraudulent transactions detected")
                .tag("type", "fraud")
                .register(meterRegistry);
    }

    /**
     * 正常交易计数器
     */
    @Bean
    public Counter normalTransactionCounter(MeterRegistry meterRegistry) {
        return Counter.builder("fraud.transactions.normal")
                .description("Total number of normal transactions processed")
                .tag("type", "normal")
                .register(meterRegistry);
    }

    /**
     * 交易处理时间计时器
     */
    @Bean
    public Timer transactionProcessingTimer(MeterRegistry meterRegistry) {
        return Timer.builder("fraud.transactions.processing.time")
                .description("Time taken to process transactions")
                .register(meterRegistry);
    }

    /**
     * 欺诈检测时间计时器
     */
    @Bean
    public Timer fraudDetectionTimer(MeterRegistry meterRegistry) {
        return Timer.builder("fraud.detection.time")
                .description("Time taken for fraud detection")
                .register(meterRegistry);
    }

    /**
     * 数据库操作时间计时器
     */
    @Bean
    public Timer databaseOperationTimer(MeterRegistry meterRegistry) {
        return Timer.builder("fraud.database.operation.time")
                .description("Time taken for database operations")
                .register(meterRegistry);
    }
}