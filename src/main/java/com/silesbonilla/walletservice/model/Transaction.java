package com.silesbonilla.walletservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(String transactionId, String walletAccountId, BigDecimal amount, String description, LocalDateTime timestamp, TransactionType transactionType, LocalDateTime createdAt) {}
