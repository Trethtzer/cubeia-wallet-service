package com.silesbonilla.walletservice.controller;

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
        when(walletService.getBalance(testWalletAccountId)).thenReturn(testWalletAccount);

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/balance", testWalletAccountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(testWalletAccountId))
                .andExpect(jsonPath("$.userId").value(testUserId))
                .andExpect(jsonPath("$.currency").value(testCurrency))
                .andExpect(jsonPath("$.balance").value(testBalance));

        verify(walletService).getBalance(testWalletAccountId);
    }

    @ParameterizedTest
    @MethodSource("nonExistentWalletAccountIds")
    void getBalance_ShouldReturn404_WhenWalletAccountDoesNotExists(String nonExistentWalletAccountId) throws Exception {
        // Given
        when(walletService.getBalance(nonExistentWalletAccountId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "Wallet account with id %s not found".formatted(nonExistentWalletAccountId)));

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/balance", nonExistentWalletAccountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    static Stream<String> nonExistentWalletAccountIds() {
        return Stream.of("nonexistent", null, "");
    }

    interface Data {
        final String testWalletAccountId = "account1";
        final String testUserId = "user1";
        final String testCurrency = "USD";
        final BigDecimal testBalance = BigDecimal.valueOf(1000.00);
    }
}
