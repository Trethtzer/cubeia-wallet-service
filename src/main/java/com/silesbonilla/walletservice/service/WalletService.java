package com.silesbonilla.walletservice.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
import com.silesbonilla.walletservice.repository.TransactionRepository;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

@Service
public class WalletService {

    private final WalletAccountRepository walletAccountRepository;
    private final TransactionRepository transactionRepository;
    
    public WalletService(WalletAccountRepository walletAccountRepository, TransactionRepository transactionRepository) {
        this.walletAccountRepository = walletAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    public WalletAccount getWalletAccount(String id) {
        if (id == null || id.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Wallet account id is required");
        }

        return walletAccountRepository.findProjectedById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account with id %s not found".formatted(id)));
    }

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

    public List<Transaction> getTransactions(String walletAccountId) {
        if (walletAccountId == null || walletAccountId.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Wallet account id is required");
        }
        return transactionRepository.findProjectedByWalletAccountId(walletAccountId);
    }
}
