package com.silesbonilla.walletservice.controller;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.model.TransactionType;
import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.service.WalletAccountService;
import com.silesbonilla.walletservice.service.TransactionService;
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

import static com.silesbonilla.walletservice.controller.WalletControllerTest.Data.*;

@WebMvcTest(WalletController.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WalletAccountService walletAccountService;

    @MockitoBean
    private TransactionService transactionService;

    private WalletAccount testWalletAccount;
    private List<Transaction> testTransactions;
    
    @BeforeEach
    void setUp() {
        testWalletAccount = new WalletAccount(
            testWalletAccountId,
            testUserId,
            testCurrency,
            testBalance,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
        testTransactions = new ArrayList<>();
        testTransactions.add(new Transaction(
            "transaction1",
            testWalletAccountId,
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
        when(walletAccountService.getAccountBalance(testWalletAccountId)).thenReturn(testAccountBalance);
        
        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/balance", testWalletAccountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.currency").value(testCurrency.toString()))
                .andExpect(jsonPath("$.balance").value(testBalance));

        verify(walletAccountService).getAccountBalance(testWalletAccountId);
    }

    @Test
    void getBalance_ShouldReturn404_WhenWalletAccountDoesNotExist() throws Exception {
        // Given
        String nonExistentId = "nonexistent";
        when(walletAccountService.getAccountBalance(nonExistentId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Wallet account with id %s not found".formatted(nonExistentId)));

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/balance", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAccount_ShouldReturnCreatedAccount_WhenRequestIsValid() throws Exception {
        // Given
        String requestBody = """
            {
                "userId": "user123",
                "currency": "USD",
                "initialBalance": 1000.00
            }
            """;

        when(walletAccountService.createAccount(any(WalletAccount.class)))
                .thenReturn(testWalletAccount);

        // When & Then
        mockMvc.perform(post("/wallet/accounts/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("account1"))
                .andExpect(jsonPath("$.userId").value("user1"))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.balance").value(1000.00));
    }

    @Test
    void createAccount_ShouldReturnBadRequest_WhenUserIdIsMissing() throws Exception {
        // Given
        String requestBody = """
            {
                "currency": "USD",
                "initialBalance": 1000.00
            }
            """;

        when(walletAccountService.createAccount(any(WalletAccount.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID is required"));

        // When & Then
        mockMvc.perform(post("/wallet/accounts/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAccount_ShouldReturnBadRequest_WhenCurrencyIsMissing() throws Exception {
        // Given
        String requestBody = """
            {
                "userId": "user123",
                "initialBalance": 1000.00
            }
            """;

        when(walletAccountService.createAccount(any(WalletAccount.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Currency is required"));

        // When & Then
        mockMvc.perform(post("/wallet/accounts/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAccount_ShouldReturnBadRequest_WhenInitialBalanceIsNegative() throws Exception {
        // Given
        String requestBody = """
            {
                "userId": "user123",
                "currency": "USD",
                "initialBalance": -100.00
            }
            """;

        when(walletAccountService.createAccount(any(WalletAccount.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Initial balance cannot be negative"));

        // When & Then
        mockMvc.perform(post("/wallet/accounts/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTransactions_ShouldReturnTransactions_WhenWalletAccountExists() throws Exception {
        // Given
        when(transactionService.getAccountTransactions(testWalletAccountId)).thenReturn(testTransactions);

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/transactions", testWalletAccountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].transactionId").value("transaction1"))
                .andExpect(jsonPath("$[0].walletAccountId").value(testWalletAccountId))
                .andExpect(jsonPath("$[0].amount").value(100.0))
                .andExpect(jsonPath("$[0].description").value("Initial deposit"))
                .andExpect(jsonPath("$[0].transactionType").value("DEPOSIT"));

        verify(transactionService).getAccountTransactions(testWalletAccountId);
    }

    @Test
    void getTransactions_ShouldReturn404_WhenWalletAccountDoesNotExist() throws Exception {
        // Given
        String nonExistentId = "nonexistent";
        when(transactionService.getAccountTransactions(nonExistentId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Wallet account with id %s not found".formatted(nonExistentId)));

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/transactions", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    interface Data {
        final String testWalletAccountId = "account1";
        final String testUserId = "user1";
        final CurrencyType testCurrency = CurrencyType.USD;
        final BigDecimal testBalance = BigDecimal.valueOf(1000.00);
        final Balance testAccountBalance = new Balance(testCurrency.toString(), testBalance);
    }
}
