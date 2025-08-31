package com.hsbc.fraud.repository;

import com.hsbc.fraud.model.FraudulentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudulentTransactionRepository extends JpaRepository<FraudulentTransaction, Long> {
    List<FraudulentTransaction> findByReason(String reason);
}
