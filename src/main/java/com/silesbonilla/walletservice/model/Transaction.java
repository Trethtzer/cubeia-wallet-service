package com.silesbonilla.walletservice.model;

public record Transaction (
    String transactionId,
    String walletAccountId,
    double amount,
    String description,
    String timestamp
) {}
