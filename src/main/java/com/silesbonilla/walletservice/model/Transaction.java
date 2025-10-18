package com.silesbonilla.walletservice.model;

public record Transaction (
    String transactionId,
    String accountId,
    double amount,
    String description,
    String timestamp
) {}
