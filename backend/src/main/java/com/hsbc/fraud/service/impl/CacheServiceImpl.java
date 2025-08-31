package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.Account;
import com.hsbc.fraud.model.RiskReason;
import com.hsbc.fraud.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@ConditionalOnProperty(name = "spring.redis.enabled", havingValue = "true")
public class CacheServiceImpl implements CacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String ACCOUNT_KEY_PREFIX = "account:";
    private static final String RISK_REASON_KEY_PREFIX = "risk_reason:";
    private static final long CACHE_TTL = 3600; // 1 hour

    @Override
    public void cacheAccountInfo(String accountId, String name, String email) {
        Account account = new Account();
        account.setAccountId(accountId);
        account.setName(name);
        account.setEmail(email);
        redisTemplate.opsForValue().set(ACCOUNT_KEY_PREFIX + accountId, account, CACHE_TTL, TimeUnit.SECONDS);
    }

    @Override
    public Account getAccountInfo(String accountId) {
        return (Account) redisTemplate.opsForValue().get(ACCOUNT_KEY_PREFIX + accountId);
    }

    @Override
    public void evictAccountInfo(String accountId) {
        redisTemplate.delete(ACCOUNT_KEY_PREFIX + accountId);
    }

    @Override
    public void cacheRiskReason(RiskReason riskReason) {
        redisTemplate.opsForValue().set(RISK_REASON_KEY_PREFIX + riskReason.getId(), riskReason, CACHE_TTL, TimeUnit.SECONDS);
    }

    @Override
    public RiskReason getRiskReason(Long id) {
        return (RiskReason) redisTemplate.opsForValue().get(RISK_REASON_KEY_PREFIX + id);
    }

    @Override
    public void evictRiskReason(Long id) {
        redisTemplate.delete(RISK_REASON_KEY_PREFIX + id);
    }
}