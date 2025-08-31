package com.hsbc.fraud.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraudulent_transaction")
public class FraudulentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    private LocalDateTime detectedAt;
    private String reason;

    public FraudulentTransaction() {}

    public FraudulentTransaction(Transaction transaction, LocalDateTime detectedAt, String reason) {
        this.transaction = transaction;
        this.detectedAt = detectedAt;
        this.reason = reason;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Transaction getTransaction() { return transaction; }
    public void setTransaction(Transaction transaction) { this.transaction = transaction; }
    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
