package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.Account;
import com.hsbc.fraud.model.RiskReason;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CacheServiceImpl Unit Tests")
public class CacheServiceImplTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private CacheServiceImpl cacheService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    @DisplayName("缓存账户信息应该成功")
    void cacheAccountInfo_ShouldCacheSuccessfully() {
        // Given
        String accountId = "ACC001";
        String name = "John Doe";
        String email = "john@example.com";

        // When
        cacheService.cacheAccountInfo(accountId, name, email);

        // Then
        verify(valueOperations).set(eq("account:ACC001"), any(Account.class), eq(3600L), eq(TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("获取账户信息应该从缓存返回")
    void getAccountInfo_ShouldReturnFromCache() {
        // Given
        String accountId = "ACC001";
        Account cachedAccount = new Account();
        cachedAccount.setAccountId(accountId);
        cachedAccount.setName("John Doe");
        when(valueOperations.get("account:ACC001")).thenReturn(cachedAccount);

        // When
        Account result = cacheService.getAccountInfo(accountId);

        // Then
        assertNotNull(result);
        assertEquals(accountId, result.getAccountId());
        assertEquals("John Doe", result.getName());
    }

    @Test
    @DisplayName("清除账户缓存应该成功")
    void evictAccountInfo_ShouldEvictSuccessfully() {
        // Given
        String accountId = "ACC001";

        // When
        cacheService.evictAccountInfo(accountId);

        // Then
        verify(redisTemplate).delete("account:ACC001");
    }

    @Test
    @DisplayName("缓存风险原因应该成功")
    void cacheRiskReason_ShouldCacheSuccessfully() {
        // Given
        RiskReason riskReason = new RiskReason();
        riskReason.setId(1L);
        riskReason.setReasonType("HIGH_AMOUNT");

        // When
        cacheService.cacheRiskReason(riskReason);

        // Then
        verify(valueOperations).set(eq("risk_reason:1"), eq(riskReason), eq(3600L), eq(TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("获取风险原因应该从缓存返回")
    void getRiskReason_ShouldReturnFromCache() {
        // Given
        Long id = 1L;
        RiskReason cachedRiskReason = new RiskReason();
        cachedRiskReason.setId(id);
        cachedRiskReason.setReasonType("HIGH_AMOUNT");
        when(valueOperations.get("risk_reason:1")).thenReturn(cachedRiskReason);

        // When
        RiskReason result = cacheService.getRiskReason(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("HIGH_AMOUNT", result.getReasonType());
    }
}