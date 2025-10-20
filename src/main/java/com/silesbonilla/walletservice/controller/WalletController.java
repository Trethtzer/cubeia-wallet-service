package com.silesbonilla.walletservice.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.service.WalletAccountService;
import com.silesbonilla.walletservice.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletAccountService walletAccountService;
    private final TransactionService transactionService;

    public WalletController(WalletAccountService walletAccountService, TransactionService transactionService) {
        this.walletAccountService = walletAccountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/accounts/{accountId}/balance")
    @ResponseStatus(HttpStatus.OK)
    public Balance getBalance(@PathVariable String accountId) {
        return walletAccountService.getAccountBalance(accountId);
    }

    @PostMapping("/accounts/create")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<WalletAccount> createAccount(@RequestBody WalletAccount walletAccount) {
        WalletAccount createdAccount = walletAccountService.createAccount(walletAccount);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
    }

    @GetMapping("/accounts/{accountId}/transactions")
    @ResponseStatus(HttpStatus.OK)
    public List<Transaction> getTransactions(@PathVariable String accountId) {
        return transactionService.getAccountTransactions(accountId);
    }

    @PostMapping("/transactions/deposit")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Transaction> deposit(@Valid @RequestBody TransactionRequest transactionRequest) {
        Transaction createdTransaction = transactionService.deposit(transactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
    }

    @PostMapping("/transactions/withdrawal")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Transaction> withdrawal(@Valid @RequestBody TransactionRequest transactionRequest) {
        Transaction createdTransaction = transactionService.withdrawal(transactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
    }
}
