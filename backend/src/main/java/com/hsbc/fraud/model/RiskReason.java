package com.hsbc.fraud.model;

import javax.persistence.*;

@Entity
@Table(name = "risk_reason")
public class RiskReason {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    private String reasonType;
    private String description;

    public RiskReason() {}

    public RiskReason(Transaction transaction, String reasonType, String description) {
        this.transaction = transaction;
        this.reasonType = reasonType;
        this.description = description;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Transaction getTransaction() { return transaction; }
    public void setTransaction(Transaction transaction) { this.transaction = transaction; }
    public String getReasonType() { return reasonType; }
    public void setReasonType(String reasonType) { this.reasonType = reasonType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
