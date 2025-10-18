package com.silesbonilla.walletservice.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction")
public class TransactionEntity {
    
    @Id
    @Column(name = "transaction_id", length = 50)
    private String transactionId;
    
    @Column(name = "wallet_account_id", length = 50, nullable = false)
    private String walletAccountId;
    
    @Column(name = "amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", length = 20, nullable = false)
    private TransactionType transactionType;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    public TransactionEntity() {
        this.createdAt = LocalDateTime.now();
    }
    
    public TransactionEntity(String transactionId, String walletAccountId, BigDecimal amount, 
                     String description, LocalDateTime timestamp, TransactionType transactionType) {
        this();
        this.transactionId = transactionId;
        this.walletAccountId = walletAccountId;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
        this.transactionType = transactionType;
    }
    
    public TransactionEntity(String transactionId, String walletAccountId, double amount, 
                     String description, String timestamp) {
        this();
        this.transactionId = transactionId;
        this.walletAccountId = walletAccountId;
        this.amount = BigDecimal.valueOf(amount);
        this.description = description;
        this.timestamp = LocalDateTime.parse(timestamp);
        this.transactionType = amount >= 0 ? TransactionType.DEPOSIT : TransactionType.WITHDRAWAL;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getWalletAccountId() {
        return walletAccountId;
    }
    
    public void setWalletAccountId(String walletAccountId) {
        this.walletAccountId = walletAccountId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public TransactionType getTransactionType() {
        return transactionType;
    }
    
    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public double getAmountAsDouble() {
        return amount.doubleValue();
    }

    public record Transaction(String transactionId, String walletAccountId, BigDecimal amount, String description, LocalDateTime timestamp, TransactionType transactionType, LocalDateTime createdAt) {}
}
