package com.hsbc.fraud.repository;

import com.hsbc.fraud.model.RiskReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiskReasonRepository extends JpaRepository<RiskReason, Long> {
    List<RiskReason> findByReasonType(String reasonType);
    List<RiskReason> findByTransactionId(long transactionId);
}
