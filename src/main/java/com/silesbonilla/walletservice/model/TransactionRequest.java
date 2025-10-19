package com.silesbonilla.walletservice.model;

import com.silesbonilla.walletservice.validation.ValidTransaction;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

@ValidTransaction
public record TransactionRequest(
    @NotNull(message = "Transaction type is required")
    TransactionType type,

    String accountId,
    String fromAccountId,
    String toAccountId,

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    BigDecimal amount,

    @Size(max = 140, message = "Description cannot exceed 140 characters")
    String description
) {}
