package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.RiskReason;
import com.hsbc.fraud.repository.RiskReasonRepository;
import com.hsbc.fraud.service.CacheService;
import com.hsbc.fraud.service.RiskReasonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskReasonServiceImpl implements RiskReasonService {

    @Autowired
    private RiskReasonRepository riskReasonRepository;

    @Autowired(required = false)
    private CacheService cacheService;

    @Override
    public RiskReason getRiskReason(Long id) {
        // Try cache first if Redis is enabled
        if (cacheService != null) {
            RiskReason cached = cacheService.getRiskReason(id);
            if (cached != null) {
                return cached;
            }
        }

        // Fallback to database
        RiskReason riskReason = riskReasonRepository.findById(id).orElse(null);
        
        // Cache the result if Redis is enabled
        if (riskReason != null && cacheService != null) {
            cacheService.cacheRiskReason(riskReason);
        }
        
        return riskReason;
    }

    @Override
    public RiskReason saveRiskReason(RiskReason riskReason) {
        RiskReason saved = riskReasonRepository.save(riskReason);
        
        // Update cache if Redis is enabled
        if (cacheService != null && saved.getId() != null) {
            cacheService.cacheRiskReason(saved);
        }
        
        return saved;
    }

    @Override
    public RiskReason updateRiskReason(RiskReason riskReason) {
        RiskReason updated = riskReasonRepository.save(riskReason);
        
        // Update cache if Redis is enabled
        if (cacheService != null && updated.getId() != null) {
            cacheService.cacheRiskReason(updated);
        }
        
        return updated;
    }

    @Override
    public List<RiskReason> getRiskReasonsByTransactionId(long transactionId) {
        return riskReasonRepository.findByTransactionId(transactionId);
    }
}