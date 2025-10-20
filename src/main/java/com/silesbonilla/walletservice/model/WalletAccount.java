package com.silesbonilla.walletservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletAccount(String id, String userId, CurrencyType currency, BigDecimal balance, LocalDateTime createdAt, LocalDateTime updatedAt) {}
