package com.silesbonilla.walletservice.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.repository.WalletRepository;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public WalletAccount getBalance(String id ) {
        if (id == null || id.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account id is required");
        }

        return walletRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account with id %s not found".formatted(id)));
    }
}
