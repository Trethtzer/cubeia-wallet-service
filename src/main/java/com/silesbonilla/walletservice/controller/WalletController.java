package com.silesbonilla.walletservice.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;
import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
import com.silesbonilla.walletservice.service.WalletService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/accounts/{accountId}/balance")
    @ResponseStatus(HttpStatus.OK)
    public Balance getBalance(@PathVariable String accountId) {
        return walletService.getWalletAccountBalance(accountId);
    }

    @PostMapping("/accounts/create")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<WalletAccount> createAccount(@RequestBody WalletAccount walletAccount) {
        WalletAccount createdAccount = walletService.createAccount(walletAccount);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
    }

    @GetMapping("/accounts/{accountId}/transactions")
    @ResponseStatus(HttpStatus.OK)
    public List<Transaction> getTransactions(@PathVariable String accountId) {
        return walletService.getTransactions(accountId);
    }

    @PostMapping("/transactions/deposit")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Transaction> deposit(@Valid @RequestBody TransactionRequest transactionRequest) {
        Transaction createdTransaction = walletService.deposit(transactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
    }

    @PostMapping("/transactions/withdrawal")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Transaction> withdrawal(@Valid @RequestBody TransactionRequest transactionRequest) {
        Transaction createdTransaction = walletService.withdrawal(transactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
    }
}
