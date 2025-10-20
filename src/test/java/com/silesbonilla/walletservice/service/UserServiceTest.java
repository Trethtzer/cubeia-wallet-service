package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.model.TransactionType;
import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.repository.TransactionRepository;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static com.silesbonilla.walletservice.service.UserServiceTest.Data.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private WalletAccountRepository walletAccountRepository;
    
    @Mock
    private TransactionRepository transactionRepository;

    private WalletAccount testWalletAccount;
    private List<Transaction> testTransactions;

    @BeforeEach
    void setUp() {
        testWalletAccount = newWalletAccount(testBalance);
        testTransactions = newTestTransactions();
    }

    @Test
    void getUserBalances_ShouldReturnBalances_WhenUserExists() {
        // Given
        when(walletAccountRepository.findProjectedAllByUserId(testUserId))
                .thenReturn(List.of(testWalletAccount));

        // When
        List<Balance> result = userService.getUserBalances(testUserId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testCurrency.toString(), result.get(0).currency());
        assertEquals(testBalance, result.get(0).balance());
        
        verify(walletAccountRepository).findProjectedAllByUserId(testUserId);
    }

    @Test
    void getUserBalances_ShouldReturnEmptyList_WhenNoBalancesExist() {
        // Given
        when(walletAccountRepository.findProjectedAllByUserId(testUserId))
                .thenReturn(Arrays.asList());

        // When
        List<Balance> result = userService.getUserBalances(testUserId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(walletAccountRepository).findProjectedAllByUserId(testUserId);
    }

    @Test
    void getUserBalances_ShouldThrowException_WhenUserIdIsNull() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            userService.getUserBalances(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getUserBalances_ShouldThrowException_WhenUserIdIsEmpty() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            userService.getUserBalances("");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getUserTransactions_ShouldReturnTransactions_WhenUserExists() {
        // Given
        when(walletAccountRepository.findProjectedAllByUserId(testUserId))
                .thenReturn(List.of(testWalletAccount));
        when(transactionRepository.findProjectedByWalletAccountIdIn(List.of(testWalletAccount.id())))
                .thenReturn(testTransactions);

        // When
        List<Transaction> result = userService.getUserTransactions(testUserId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("transaction1", result.get(0).transactionId());
        assertEquals("transaction2", result.get(1).transactionId());
        
        verify(walletAccountRepository).findProjectedAllByUserId(testUserId);
    }

    @Test
    void getUserTransactions_ShouldReturnEmptyList_WhenNoTransactionsExist() {
        // Given
        when(walletAccountRepository.findProjectedAllByUserId(testUserId))
                .thenReturn(Arrays.asList());

        // When
        List<Transaction> result = userService.getUserTransactions(testUserId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(walletAccountRepository).findProjectedAllByUserId(testUserId);
    }

    @Test
    void getUserTransactions_ShouldThrowException_WhenUserIdIsNull() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            userService.getUserTransactions(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getUserTransactions_ShouldThrowException_WhenUserIdIsEmpty() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            userService.getUserTransactions("");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    interface Data {
        final String testAccountId = "account1";
        final String testUserId = "user1";
        final CurrencyType testCurrency = CurrencyType.USD;
        final BigDecimal testBalance = BigDecimal.valueOf(1000.00);
        
        static List<Transaction> newTestTransactions () {
            return List.of(
                new Transaction(
                    "transaction1",
                    testAccountId,
                    BigDecimal.valueOf(100.00),
                    "Initial deposit",
                    LocalDateTime.now(),
                    TransactionType.DEPOSIT,
                    LocalDateTime.now()
                ),
                new Transaction(
                    "transaction2",
                    testAccountId,
                    BigDecimal.valueOf(50.00),
                    "Purchase",
                    LocalDateTime.now(),
                    TransactionType.WITHDRAWAL,
                    LocalDateTime.now()
            ));
        };
        
        static WalletAccount newWalletAccount(BigDecimal balance) {
            return new WalletAccount(testAccountId, testUserId, testCurrency, balance, LocalDateTime.now(), LocalDateTime.now());
        }
    }
}
