package com.silesbonilla.walletservice.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.service.UserService;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}/balance")
    @ResponseStatus(HttpStatus.OK)
    public List<Balance> getBalances(@PathVariable String userId) {
        return userService.getUserBalances(userId);
    }

    @GetMapping("/{userId}/transactions")
    @ResponseStatus(HttpStatus.OK)
    public List<Transaction> getTransactions(@PathVariable String userId) {
        return userService.getUserTransactions(userId);
    }
}
