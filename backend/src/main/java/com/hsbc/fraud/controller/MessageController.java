package com.hsbc.fraud.controller;

import com.hsbc.fraud.integration.MessageQueueService;
import com.hsbc.fraud.model.Transaction;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Message Queue Management", description = "Operations for sending transactions to message queue")
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private MessageQueueService messageQueueService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 发送交易到消息队列
     */
    @PostMapping("/transaction")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Send transaction to message queue", description = "Send a transaction to message queue for processing")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Message sent successfully"),
        @ApiResponse(responseCode = "500", description = "Failed to send message")
    })
    public ResponseEntity<String> sendTransactionMessage(@RequestBody Transaction transaction) {
        try {
            String messageBody = objectMapper.writeValueAsString(transaction);
            boolean success = messageQueueService.sendMessage(messageBody, transaction.getTransactionId());
            
            if (success) {
                logger.info("Transaction message sent successfully: {}", transaction.getTransactionId());
                return ResponseEntity.ok("Transaction message sent successfully");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send transaction message");
            }
        } catch (Exception e) {
            logger.error("Error sending transaction message", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error sending transaction message: " + e.getMessage());
        }
    }
}