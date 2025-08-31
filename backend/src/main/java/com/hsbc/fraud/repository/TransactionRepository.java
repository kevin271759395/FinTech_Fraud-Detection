package com.hsbc.fraud.repository;

import com.hsbc.fraud.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Transaction findByTransactionId(String transactionId);

    List<Transaction> findByAccountId(String accountId);

    List<Transaction> findByIsFraudulent(boolean isFraudulent);

    List<Transaction> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    List<Transaction> findByAmountGreaterThanAndIsFraudulentFalse(Double amount);

    Page<Transaction> findByAccountId(String accountId, Pageable pageable);

    Page<Transaction> findByIsFraudulent(boolean isFraudulent, Pageable pageable);

    Page<Transaction> findByTimestampBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
}