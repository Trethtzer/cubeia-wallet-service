package com.silesbonilla.walletservice.model;

public record WalletAccount(
    String id,
    String userId,
    String currency,
    double balance
) {}
