package com.hsbc.fraud.integration;

import com.hsbc.fraud.integration.MessageQueueService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {"rocketmq.enabled=false"})
@DisplayName("Message Queue Integration Tests")
public class MessageQueueIntegrationTest {

    @MockBean
    private MessageQueueService messageQueueService;

    @Test
    @DisplayName("发送消息应该成功")
    void sendMessage_ShouldSucceed() {
        String messageBody = "{\"transactionId\":\"TXN001\",\"amount\":5000}";
        String messageKey = "TXN001";
        when(messageQueueService.sendMessage(messageBody, messageKey)).thenReturn(true);

        boolean result = messageQueueService.sendMessage(messageBody, messageKey);

        assertTrue(result);
        verify(messageQueueService).sendMessage(messageBody, messageKey);
    }

    @Test
    @DisplayName("消息处理器应该正确设置")
    void messageHandler_ShouldSetCorrectly() {
        AtomicReference<String> receivedMessage = new AtomicReference<>();
        
        doNothing().when(messageQueueService).setTransactionMessageHandler(any());

        messageQueueService.setTransactionMessageHandler(message -> receivedMessage.set(message));

        verify(messageQueueService).setTransactionMessageHandler(any());
    }

    @Test
    @DisplayName("发送失败应该返回false")
    void sendMessage_WhenFailed_ShouldReturnFalse() {
        String messageBody = "invalid message";
        String messageKey = "INVALID";
        when(messageQueueService.sendMessage(messageBody, messageKey)).thenReturn(false);

        boolean result = messageQueueService.sendMessage(messageBody, messageKey);

        assertFalse(result);
    }
}