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

import com.silesbonilla.walletservice.model.TransactionEntity;
import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.TransactionType;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
import com.silesbonilla.walletservice.repository.TransactionRepository;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

import org.springframework.validation.annotation.Validated;

@Validated
@Service
public class TransactionService {

    private final WalletAccountRepository walletAccountRepository;
    private final TransactionRepository transactionRepository;
    
    public TransactionService(WalletAccountRepository walletAccountRepository, TransactionRepository transactionRepository) {
        this.walletAccountRepository = walletAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAccountTransactions(String walletAccountId) {
        if (walletAccountId == null || walletAccountId.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Wallet account id is required");
        }
        return transactionRepository.findProjectedByWalletAccountId(walletAccountId);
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
