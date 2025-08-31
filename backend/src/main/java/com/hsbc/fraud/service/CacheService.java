package com.hsbc.fraud.service;

import com.hsbc.fraud.model.Account;
import com.hsbc.fraud.model.RiskReason;

public interface CacheService {
    void cacheAccountInfo(String accountId, String name, String email);
    Account getAccountInfo(String accountId);
    void evictAccountInfo(String accountId);
    
    void cacheRiskReason(RiskReason riskReason);
    RiskReason getRiskReason(Long id);
    void evictRiskReason(Long id);
}