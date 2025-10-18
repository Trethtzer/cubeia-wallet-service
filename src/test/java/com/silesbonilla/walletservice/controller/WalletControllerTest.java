package com.silesbonilla.walletservice.controller;

import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WalletController.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WalletService walletService;

    private WalletAccount testAccount;
    private String testAccountId;
    private String testUserId;

    @BeforeEach
    void setUp() {
        testAccountId = "account1";
        testUserId = "user1";
        
        testAccount = new WalletAccount(
            testAccountId,
            testUserId,
            "USD",
            1000.00
        );
    }

    @Test
    void getBalance_ShouldReturnAccountBalance_WhenAccountExists() throws Exception {
        // Given
        when(walletService.getBalance(testAccountId)).thenReturn(testAccount);

        // When & Then
        mockMvc.perform(get("/wallet/accounts/{accountId}/balance", testAccountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accountId").value(testAccountId))
                .andExpect(jsonPath("$.userId").value(testUserId))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.balance").value(1000.00));

        verify(walletService).getBalance(testAccountId);
    }
}
