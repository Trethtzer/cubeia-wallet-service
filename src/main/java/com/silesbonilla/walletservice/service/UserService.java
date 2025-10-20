package com.silesbonilla.walletservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.repository.TransactionRepository;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

@Service
public class UserService {

    private final WalletAccountRepository walletAccountRepository;
    private final TransactionRepository transactionRepository;
    
    public UserService(WalletAccountRepository walletAccountRepository, TransactionRepository transactionRepository) {
        this.walletAccountRepository = walletAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<Balance> getUserBalances(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "User ID is required");
        }

        return walletAccountRepository.findProjectedAllByUserId(userId).stream()
            .map(walletAccount -> new Balance(walletAccount.currency().toString(), walletAccount.balance()))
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
}
