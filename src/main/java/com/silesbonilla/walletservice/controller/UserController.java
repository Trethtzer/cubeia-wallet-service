package com.silesbonilla.walletservice.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;
import com.silesbonilla.walletservice.service.WalletService;

@RestController
@RequestMapping("/user")
public class UserController {

    private final WalletService walletService;
    public UserController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/{userId}/balance")
    @ResponseStatus(HttpStatus.OK)
    public List<Balance> getBalances(@PathVariable String userId) {
        return walletService.getUserBalances(userId);
    }

    @GetMapping("/{userId}/transactions")
    @ResponseStatus(HttpStatus.OK)
    public List<Transaction> getTransactions(@PathVariable String userId) {
        return walletService.getUserTransactions(userId);
    }
}
