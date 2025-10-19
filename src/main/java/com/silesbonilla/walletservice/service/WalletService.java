package com.silesbonilla.walletservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.TransactionEntity;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;
import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.TransactionType;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
import com.silesbonilla.walletservice.repository.TransactionRepository;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

import org.springframework.validation.annotation.Validated;

@Validated
@Service
public class WalletService {

    private final WalletAccountRepository walletAccountRepository;
    private final TransactionRepository transactionRepository;
    
    public WalletService(WalletAccountRepository walletAccountRepository, TransactionRepository transactionRepository) {
        this.walletAccountRepository = walletAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public Balance getWalletAccountBalance(String id) {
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
    public List<Transaction> getTransactions(String walletAccountId) {
        if (walletAccountId == null || walletAccountId.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Wallet account id is required");
        }
        return transactionRepository.findProjectedByWalletAccountId(walletAccountId);
    }

    @Transactional(readOnly = true)
    public List<Balance> getUserBalances(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "User ID is required");
        }

        return walletAccountRepository.findProjectedAllByUserId(userId).stream()
            .map(walletAccount -> new Balance(walletAccount.currency().toString(), walletAccount.balance())) //TODO group by currency type and sum the balances
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Transaction> getUserTransactions(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "User ID is required");
        }

        List<String> walletAccountIds = walletAccountRepository
                .findProjectedAllByUserId(userId)
                .stream()
                .map(WalletAccount::id)
                .distinct()
                .toList();

        if (walletAccountIds.isEmpty()) {
            return List.of();
        }

        return transactionRepository.findProjectedByWalletAccountIdIn(walletAccountIds);
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class}, maxAttempts = 3)
    public Transaction deposit(@NotNull @Valid TransactionRequest transactionRequest) {
        String accountId = transactionRequest.accountId();
        
        WalletAccountEntity walletAccount = walletAccountRepository.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account with id %s not found".formatted(accountId)));
        
        BigDecimal newBalance = walletAccount.getBalance().add(transactionRequest.amount());
        walletAccount.setBalance(newBalance);
        walletAccount.setUpdatedAt(LocalDateTime.now());
        
        walletAccountRepository.save(walletAccount);
        
        String transactionId = UUID.randomUUID().toString();
        TransactionEntity transactionEntity = new TransactionEntity(
            transactionId,
            accountId,
            transactionRequest.amount(),
            transactionRequest.description(),
            LocalDateTime.now(),
            TransactionType.DEPOSIT
        );
        
        TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

        return new Transaction(
            savedTransaction.getTransactionId(),
            savedTransaction.getWalletAccountId(),
            savedTransaction.getAmount(),
            savedTransaction.getDescription(),
            savedTransaction.getTimestamp(),
            savedTransaction.getTransactionType(),
            savedTransaction.getCreatedAt()
        );
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class}, maxAttempts = 3)
    public Transaction withdrawal(@NotNull @Valid TransactionRequest transactionRequest) {
        String accountId = transactionRequest.accountId();
        
        WalletAccountEntity walletAccount = walletAccountRepository.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Wallet account with id %s not found".formatted(accountId)));
        
        BigDecimal newBalance = walletAccount.getBalance().subtract(transactionRequest.amount());
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        walletAccount.setBalance(newBalance);
        walletAccount.setUpdatedAt(LocalDateTime.now());
        
        walletAccountRepository.save(walletAccount);
        
        String transactionId = UUID.randomUUID().toString();
        TransactionEntity transactionEntity = new TransactionEntity(
            transactionId,
            accountId,
            transactionRequest.amount(),
            transactionRequest.description(),
            LocalDateTime.now(),
            TransactionType.WITHDRAWAL
        );
        
        TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

        return new Transaction(
            savedTransaction.getTransactionId(),
            savedTransaction.getWalletAccountId(),
            savedTransaction.getAmount(),
            savedTransaction.getDescription(),
            savedTransaction.getTimestamp(),
            savedTransaction.getTransactionType(),
            savedTransaction.getCreatedAt()
        );
    }
}
