package com.silesbonilla.walletservice.controller;

import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
import com.silesbonilla.walletservice.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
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
import java.util.stream.Stream;

import static com.silesbonilla.walletservice.controller.WalletControllerTest.Data.*;

@WebMvcTest(WalletController.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WalletService walletService;

    private WalletAccount testWalletAccount;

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
    }

    @Test
    void getBalance_ShouldReturnBalance_WhenWalletAccountExists() throws Exception {
        // Given
        when(walletService.getWalletAccount(testWalletAccountId)).thenReturn(testWalletAccount);

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/balance", testWalletAccountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string(testBalance.toString()));

        verify(walletService).getWalletAccount(testWalletAccountId);
    }

    @ParameterizedTest
    @MethodSource("nonExistentWalletAccountIds")
    void getBalance_ShouldReturn404_WhenWalletAccountDoesNotExists(String nonExistentWalletAccountId) throws Exception {
        // Given
        when(walletService.getWalletAccount(nonExistentWalletAccountId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Wallet account with id %s not found".formatted(nonExistentWalletAccountId)));

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/balance", nonExistentWalletAccountId)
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

        when(walletService.createAccount(any(WalletAccount.class)))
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

        when(walletService.createAccount(any(WalletAccount.class)))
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

        when(walletService.createAccount(any(WalletAccount.class)))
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

        when(walletService.createAccount(any(WalletAccount.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Initial balance cannot be negative"));

        // When & Then
        mockMvc.perform(post("/wallet/accounts/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    static Stream<String> nonExistentWalletAccountIds() {
        return Stream.of("nonexistent", null, "");
    }

    interface Data {
        final String testWalletAccountId = "account1";
        final String testUserId = "user1";
        final CurrencyType testCurrency = CurrencyType.USD;
        final BigDecimal testBalance = BigDecimal.valueOf(1000.00);
    }
}
