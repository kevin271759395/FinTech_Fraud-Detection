package com.hsbc.fraud.service;

import com.hsbc.fraud.model.RiskReason;
import java.util.List;

public interface RiskReasonService {
    RiskReason getRiskReason(Long id);
    RiskReason saveRiskReason(RiskReason riskReason);
    RiskReason updateRiskReason(RiskReason riskReason);
    List<RiskReason> getRiskReasonsByTransactionId(long transactionId);
}