package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.WalletAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    private WalletService walletService;
    private String testAccountId;
    private String testUserId;
    private String testCurrency;
    private double testBalance;

    @BeforeEach
    void setUp() {
        walletService = new WalletService();
        testAccountId = "account1";
        testUserId = "user1";
        testCurrency = "USD";
        testBalance = 1000.00;
    }

    @Test
    void getBalance_ShouldReturnAccount_WhenAccountExists() {
        // When
        WalletAccount account = walletService.getBalance(testAccountId);

        // Then
        assertNotNull(account);
        assertEquals(testAccountId, account.accountId());
        assertEquals(testUserId, account.userId());
        assertEquals(testCurrency, account.currency());
        assertEquals(testBalance, account.balance());
    }
}
