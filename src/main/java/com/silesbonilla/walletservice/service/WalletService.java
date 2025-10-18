package com.silesbonilla.walletservice.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

@Service
public class WalletService {

    private final WalletAccountRepository walletAccountRepository;

    public WalletService(WalletAccountRepository walletAccountRepository) {
        this.walletAccountRepository = walletAccountRepository;
    }

    public WalletAccount getWalletAccount(String id) {
        if (id == null || id.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account id is required");
        }

        return walletAccountRepository.findProjectedById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account with id %s not found".formatted(id)));
    }
}
