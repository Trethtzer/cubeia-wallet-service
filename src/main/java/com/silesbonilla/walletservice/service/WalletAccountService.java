package com.silesbonilla.walletservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

@Service
public class WalletAccountService {

    private final WalletAccountRepository walletAccountRepository;
    
    public WalletAccountService(WalletAccountRepository walletAccountRepository) {
        this.walletAccountRepository = walletAccountRepository;
    }

    @Transactional(readOnly = true)
    public Balance getAccountBalance(String id) {
        if (id == null || id.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Wallet account id is required");
        }

        WalletAccount walletAccount = walletAccountRepository.findProjectedById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account with id %s not found".formatted(id)));

        return new Balance(walletAccount.currency().toString(), walletAccount.balance());
    }

    @Transactional
    public WalletAccount createAccount(WalletAccount walletAccount) {

        if (walletAccount.userId() == null || walletAccount.userId().trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "User ID is required");
        }
        
        if (walletAccount.currency() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Currency is required");
        }
        
        if (walletAccount.balance() != null && walletAccount.balance().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Initial balance cannot be negative");
        }

        String accountId = UUID.randomUUID().toString();

        WalletAccountEntity walletAccountEntity = new WalletAccountEntity(
            accountId,
            walletAccount.userId().trim(),
            walletAccount.currency(),
            walletAccount.balance() == null ? BigDecimal.ZERO : walletAccount.balance()
        );
        
        WalletAccountEntity savedEntity = walletAccountRepository.save(walletAccountEntity);
        
        return new WalletAccount(
            savedEntity.getId(),
            savedEntity.getUserId(),
            savedEntity.getCurrency(),
            savedEntity.getBalance(),
            savedEntity.getCreatedAt(),
            savedEntity.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<WalletAccount> getAccountsByUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "User ID is required");
        }

        return walletAccountRepository.findProjectedAllByUserId(userId);
    }
}
