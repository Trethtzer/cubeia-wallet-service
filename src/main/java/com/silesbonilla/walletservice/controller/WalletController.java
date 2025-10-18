package com.silesbonilla.walletservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;

import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
import com.silesbonilla.walletservice.service.WalletService;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/accounts/{accountId}/balance")
    @ResponseStatus(HttpStatus.OK)
    public WalletAccount getBalance(@PathVariable String accountId) {
        //TODO Acutally return just balance.
        return walletService.getBalance(accountId);
    }
}
