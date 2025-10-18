package com.silesbonilla.walletservice.service;

import org.springframework.stereotype.Service;

import com.silesbonilla.walletservice.model.WalletAccount;

@Service
public class WalletService {

    public WalletAccount getBalance(String accountId) {
        return new WalletAccount(accountId, "user1", "USD", 1000.00);
    }
}
