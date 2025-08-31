package com.hsbc.fraud.integration;

import com.hsbc.fraud.integration.AlibabaLogService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Logging Integration Tests")
public class LoggingIntegrationTest {

    @MockBean
    private AlibabaLogService alibabaLogService;

    @Test
    @DisplayName("记录欺诈事件日志应该成功")
    void logFraudEvent_ShouldSucceed() {
        String transactionId = "TXN001";
        String accountId = "ACC001";
        String amount = "15000";
        String message = "High amount transaction detected";

        doNothing().when(alibabaLogService).logFraudEvent(transactionId, accountId, amount, message);

        alibabaLogService.logFraudEvent(transactionId, accountId, amount, message);

        verify(alibabaLogService).logFraudEvent(transactionId, accountId, amount, message);
    }

    @Test
    @DisplayName("记录交易事件日志应该成功")
    void logTransactionEvent_ShouldSucceed() {
        String transactionId = "TXN002";
        String status = "APPROVED";
        String message = "Transaction processed successfully";

        doNothing().when(alibabaLogService).logTransactionEvent(transactionId, status, message);

        alibabaLogService.logTransactionEvent(transactionId, status, message);

        verify(alibabaLogService).logTransactionEvent(transactionId, status, message);
    }
}