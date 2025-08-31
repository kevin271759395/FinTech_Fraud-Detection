package com.hsbc.fraud.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsbc.fraud.model.Transaction;
import com.hsbc.fraud.service.TransactionService;
import com.hsbc.fraud.service.RiskReasonService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@DisplayName("TransactionController Unit Tests")
public class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private RiskReasonService riskReasonService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("处理正常交易应该返回201状态")
    void processTransaction_NormalTransaction_ShouldReturn201() throws Exception {
        Transaction transaction = createTransaction("TXN001", "ACC001", "ACC002", new BigDecimal("5000"));
        transaction.setStatus("APPROVED");
        when(transactionService.processTransaction(any(Transaction.class))).thenReturn(transaction);

        mockMvc.perform(post("/api/transactions")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transaction)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.fraudulent").value(false));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("处理欺诈交易应该返回403状态")
    void processTransaction_FraudulentTransaction_ShouldReturn403() throws Exception {
        Transaction transaction = createTransaction("TXN002", "ACC001", "ACC002", new BigDecimal("15000"));
        transaction.setFraudulent(true);
        transaction.setStatus("FLAGGED_FOR_REVIEW");
        when(transactionService.processTransaction(any(Transaction.class))).thenReturn(transaction);

        mockMvc.perform(post("/api/transactions")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transaction)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.fraudulent").value(true));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("分页获取账户交易应该返回分页结果")
    void getTransactionsByAccountIdPaged_ShouldReturnPagedResult() throws Exception {
        List<Transaction> transactions = Arrays.asList(createTransaction("TXN003", "ACC001", "ACC002", new BigDecimal("5000")));
        Page<Transaction> page = new PageImpl<>(transactions, PageRequest.of(0, 10), 1);
        when(transactionService.getTransactionsByAccountId(anyString(), any())).thenReturn(page);

        mockMvc.perform(get("/api/transactions/account/ACC001/paged")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("异步处理交易应该返回202状态")
    void processTransactionAsync_ShouldReturn202() throws Exception {
        Transaction transaction = createTransaction("ASYNC001", "ACC001", "ACC002", new BigDecimal("5000"));
        when(transactionService.processTransactionAsync(any(Transaction.class)))
                .thenReturn(CompletableFuture.completedFuture(transaction));

        mockMvc.perform(post("/api/transactions/async")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transaction)))
                .andExpect(status().isAccepted())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Transaction processing started")));
    }

    @Test
    @DisplayName("未认证用户应该返回401状态")
    void processTransaction_Unauthenticated_ShouldReturn401() throws Exception {
        Transaction transaction = createTransaction("TXN004", "ACC001", "ACC002", new BigDecimal("5000"));

        mockMvc.perform(post("/api/transactions")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transaction)))
                .andExpect(status().isUnauthorized());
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