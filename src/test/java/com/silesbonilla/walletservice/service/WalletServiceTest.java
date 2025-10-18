package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @InjectMocks
    private WalletService walletService;

    @Mock
    private WalletAccountRepository walletAccountRepository;

    private WalletAccount testWalletAccount;

    @BeforeEach
    void setUp() {
        testWalletAccount = new WalletAccount(
            testAccountId,
            testUserId,
            testCurrency,
            testBalance,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }

    @Test
    void getBalance_ShouldReturnAccount_WhenAccountExists() {
        // Given
        when(walletAccountRepository.findProjectedById(testAccountId)).thenReturn(Optional.of(testWalletAccount));

        // When
        WalletAccount walletAccount = walletService.getWalletAccount(testAccountId);

        // Then
        assertNotNull(walletAccount);
        assertEquals(testAccountId, walletAccount.id());
        assertEquals(testUserId, walletAccount.userId());
        assertEquals(testCurrency, walletAccount.currency());
        assertEquals(testBalance, walletAccount.balance());
        
        verify(walletAccountRepository).findProjectedById(testAccountId);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountDoesNotExist() {
        // Given
        String nonExistentAccountId = "nonexistent";
        when(walletAccountRepository.findProjectedById(nonExistentAccountId)).thenReturn(Optional.empty());

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getWalletAccount(nonExistentAccountId);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id %s not found".formatted(nonExistentAccountId), exception.getReason());
        
        verify(walletAccountRepository).findProjectedById(nonExistentAccountId);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountIdIsNull() {
        
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getWalletAccount(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountIdIsEmpty() {

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getWalletAccount("");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    interface Data {
        final String testAccountId = "account1";
        final String testUserId = "user1";
        final CurrencyType testCurrency = CurrencyType.USD;
        final BigDecimal testBalance = BigDecimal.valueOf(1000.00);
    }
}
