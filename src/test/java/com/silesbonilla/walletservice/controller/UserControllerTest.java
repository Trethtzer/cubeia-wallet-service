package com.silesbonilla.walletservice.controller;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;
import com.silesbonilla.walletservice.model.TransactionType;
import com.silesbonilla.walletservice.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;  

import static com.silesbonilla.walletservice.controller.UserControllerTest.Data.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WalletService walletService;

    private List<Balance> testBalances;
    private List<Transaction> testTransactions;
    
    @BeforeEach
    void setUp() {
        testBalances = new ArrayList<>();
        testBalances.add(new Balance(testCurrency.toString(), testBalance));
        testTransactions = new ArrayList<>();
        testTransactions.add(new Transaction(
            "transaction1",
            testUserId,
            BigDecimal.valueOf(100.00),
            "Initial deposit",
            LocalDateTime.now(),
            TransactionType.DEPOSIT,
            LocalDateTime.now()
        ));
    }

    @Test
    void getBalance_ShouldReturnBalance_WhenWalletAccountExists() throws Exception {
        // Given
        when(walletService.getUserBalances(testUserId)).thenReturn(testBalances);
        
        // When & Then
        mockMvc.perform(get("/user/{userId}/balance", testUserId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].currency").value(testCurrency.toString()))
                .andExpect(jsonPath("$[0].balance").value(testBalance));

        verify(walletService).getUserBalances(testUserId);
    }

    @Test
    void getBalance_ShouldReturn404_WhenWalletAccountDoesNotExist() throws Exception {
        // Given
        String nonExistentId = "nonexistent";
        when(walletService.getUserBalances(nonExistentId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Wallet account with id %s not found".formatted(nonExistentId)));

        // When & Then
        mockMvc.perform(get("/user/{userId}/balance", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTransactions_ShouldReturnTransactions_WhenUserExists() throws Exception {
        // Given
        when(walletService.getUserTransactions(testUserId)).thenReturn(testTransactions);

        // When & Then
        mockMvc.perform(get("/user/{userId}/transactions", testUserId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].transactionId").value("transaction1"))
                .andExpect(jsonPath("$[0].walletAccountId").value(testUserId))
                .andExpect(jsonPath("$[0].amount").value(100.0))
                .andExpect(jsonPath("$[0].description").value("Initial deposit"))
                .andExpect(jsonPath("$[0].transactionType").value("DEPOSIT"));

        verify(walletService).getUserTransactions(testUserId);
    }

    @Test
    void getTransactions_ShouldReturn404_WhenWalletAccountDoesNotExist() throws Exception {
        // Given
        String nonExistentId = "nonexistent";
        when(walletService.getUserTransactions(nonExistentId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Wallet account with id %s not found".formatted(nonExistentId)));

        // When & Then
        mockMvc.perform(get("/user/{userId}/transactions", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    interface Data {
        final String testUserId = "user1";
        final CurrencyType testCurrency = CurrencyType.USD;
        final BigDecimal testBalance = BigDecimal.valueOf(1000.00);
    }
}
