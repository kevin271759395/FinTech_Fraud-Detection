package com.hsbc.fraud.resilience;

import com.hsbc.fraud.config.ResilienceTestConfiguration;
import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.service.TransactionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(ResilienceTestConfiguration.class)
@DisplayName("弹性测试 (Resilience Tests)")
public class ResilienceTest {

    @Autowired
    private TransactionService transactionService;

    @Test
    @Timeout(60)
    @DisplayName("高并发处理测试 - 服务应该能处理50个并发请求")
    void service_ShouldHandleConcurrentRequests() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<CompletableFuture<Transaction>> futures = new ArrayList<>();
        List<Exception> exceptions = new CopyOnWriteArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < 50; i++) {
            final int index = i;
            CompletableFuture<Transaction> future = CompletableFuture.supplyAsync(() -> {
                try {
                    Transaction transaction = createTransaction("TXN" + index, "ACC001", "ACC002", new BigDecimal("5000"));
                    return transactionService.processTransaction(transaction);
                } catch (Exception e) {
                    exceptions.add(e);
                    throw new RuntimeException(e);
                }
            }, executor);
            futures.add(future);
        }

        // 等待所有任务完成
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0])
        );
        
        assertDoesNotThrow(() -> allFutures.get(45, TimeUnit.SECONDS));
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        // 验证结果
        int successCount = 0;
        for (CompletableFuture<Transaction> future : futures) {
            if (future.isDone() && !future.isCompletedExceptionally()) {
                Transaction result = future.join();
                if (result != null) {
                    successCount++;
                }
            }
        }
        
        executor.shutdown();
        
        // 断言
        assertTrue(successCount >= 45, "至少45个请求应该成功处理，实际成功: " + successCount);
        assertTrue(duration < 30000, "处理时间应该少于30秒，实际: " + duration + "ms");
        assertTrue(exceptions.size() < 5, "异常数量应该少于5个，实际: " + exceptions.size());
        
        System.out.println("并发测试完成 - 成功处理: " + successCount + "/50, 耗时: " + duration + "ms");
    }

    @Test
    @Timeout(15)
    @DisplayName("异步处理弹性测试 - 多个异步任务应该正确完成")
    void asyncProcessing_ShouldWorkCorrectly() throws Exception {
        List<CompletableFuture<Transaction>> asyncTasks = new ArrayList<>();
        
        // 创建多个异步任务
        for (int i = 0; i < 10; i++) {
            Transaction transaction = createTransaction("ASYNC" + String.format("%03d", i), 
                "ACC001", "ACC002", new BigDecimal("5000"));
            CompletableFuture<Transaction> future = transactionService.processTransactionAsync(transaction);
            asyncTasks.add(future);
        }
        
        // 等待所有异步任务完成
        CompletableFuture<Void> allTasks = CompletableFuture.allOf(
            asyncTasks.toArray(new CompletableFuture[0])
        );
        
        assertDoesNotThrow(() -> allTasks.get(12, TimeUnit.SECONDS));
        
        // 验证结果
        for (int i = 0; i < asyncTasks.size(); i++) {
            Transaction result = asyncTasks.get(i).get();
            assertNotNull(result, "异步任务 " + i + " 结果不应为空");
            assertEquals("ASYNC" + String.format("%03d", i), result.getTransactionId());
        }
        
        System.out.println("异步处理测试完成 - 成功处理 " + asyncTasks.size() + " 个异步任务");
    }

    @Test
    @Timeout(10)
    @DisplayName("异步日志弹性测试 - 大量日志记录应该正确处理")
    void asyncLogging_ShouldWorkCorrectly() throws Exception {
        List<CompletableFuture<Void>> logTasks = new ArrayList<>();
        
        // 创建大量异步日志任务
        for (int i = 0; i < 100; i++) {
            CompletableFuture<Void> future = transactionService.logTransactionAsync(
                "LOG" + String.format("%03d", i), 
                "弹性测试日志消息 - 批次 " + i
            );
            logTasks.add(future);
        }
        
        // 等待所有日志任务完成
        CompletableFuture<Void> allLogs = CompletableFuture.allOf(
            logTasks.toArray(new CompletableFuture[0])
        );
        
        assertDoesNotThrow(() -> allLogs.get(8, TimeUnit.SECONDS));
        
        // 验证所有任务都已完成
        for (CompletableFuture<Void> task : logTasks) {
            assertTrue(task.isDone(), "所有日志任务都应该完成");
            assertFalse(task.isCompletedExceptionally(), "日志任务不应该异常完成");
        }
        
        System.out.println("异步日志测试完成 - 成功处理 " + logTasks.size() + " 个日志任务");
    }

    @Test
    @Timeout(30)
    @DisplayName("异常恢复弹性测试 - 服务应该能从各种异常中恢复")
    void service_ShouldRecoverFromExceptions() {
        List<Exception> caughtExceptions = new ArrayList<>();
        int successCount = 0;
        int totalAttempts = 20;
        
        for (int i = 0; i < totalAttempts; i++) {
            try {
                if (i % 4 == 0) {
                    // 每4次尝试一次无效交易（null transactionId）
                    Transaction invalidTransaction = createTransaction(null, "ACC001", "ACC002", new BigDecimal("5000"));
                    transactionService.processTransaction(invalidTransaction);
                } else if (i % 7 == 0) {
                    // 每7次尝试一次无效金额
                    Transaction invalidAmountTransaction = createTransaction("INVALID" + i, "ACC001", "ACC002", null);
                    transactionService.processTransaction(invalidAmountTransaction);
                } else {
                    // 正常交易
                    Transaction validTransaction = createTransaction("VALID" + String.format("%03d", i), 
                        "ACC001", "ACC002", new BigDecimal("5000"));
                    Transaction result = transactionService.processTransaction(validTransaction);
                    
                    assertNotNull(result, "有效交易结果不应为空");
                    successCount++;
                }
            } catch (Exception e) {
                caughtExceptions.add(e);
                // 验证服务在异常后仍能继续工作
                try {
                    Transaction recoveryTransaction = createTransaction("RECOVERY" + i, "ACC001", "ACC002", new BigDecimal("1000"));
                    Transaction recoveryResult = transactionService.processTransaction(recoveryTransaction);
                    if (recoveryResult != null) {
                        successCount++;
                    }
                } catch (Exception recoveryException) {
                    caughtExceptions.add(recoveryException);
                }
            }
        }
        
        // 断言
        assertTrue(caughtExceptions.size() > 0, "应该捕获到一些异常");
        assertTrue(successCount > totalAttempts / 2, "成功处理的交易应该超过一半，实际: " + successCount + "/" + totalAttempts);
        assertTrue(caughtExceptions.size() < totalAttempts / 2, "异常数量应该少于一半，实际: " + caughtExceptions.size());
        
        System.out.println("异常恢复测试完成 - 成功处理: " + successCount + ", 捕获异常: " + caughtExceptions.size());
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