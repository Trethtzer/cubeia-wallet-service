package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static com.silesbonilla.walletservice.service.WalletServiceTest.Data.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @InjectMocks
    private WalletService walletService;

    @Mock
    private WalletRepository walletRepository;

    private WalletAccount testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new WalletAccount(
            testAccountId,
            testUserId,
            testCurrency,
            testBalance
        );
    }

    @Test
    void getBalance_ShouldReturnAccount_WhenAccountExists() {
        // Given
        when(walletRepository.findById(testAccountId)).thenReturn(Optional.of(testAccount));

        // When
        WalletAccount account = walletService.getBalance(testAccountId);

        // Then
        assertNotNull(account);
        assertEquals(testAccountId, account.id());
        assertEquals(testUserId, account.userId());
        assertEquals(testCurrency, account.currency());
        assertEquals(testBalance, account.balance());
        
        verify(walletRepository).findById(testAccountId);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountDoesNotExist() {
        // Given
        String nonExistentAccountId = "nonexistent";
        when(walletRepository.findById(nonExistentAccountId)).thenReturn(Optional.empty());

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getBalance(nonExistentAccountId);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id %s not found".formatted(nonExistentAccountId), exception.getReason());
        
        verify(walletRepository).findById(nonExistentAccountId);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountIdIsNull() {
        
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getBalance(null);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(walletRepository);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountIdIsEmpty() {

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getBalance("");
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(walletRepository);
    }

    interface Data {
        final String testAccountId = "account1";
        final String testUserId = "user1";
        final String testCurrency = "USD";
        final double testBalance = 1000.00;
    }
}
