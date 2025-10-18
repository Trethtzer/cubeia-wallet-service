package com.silesbonilla.walletservice.model;

public record WalletAccount(
    String accountId,
    String userId,
    String currency,
    double balance
) {}
