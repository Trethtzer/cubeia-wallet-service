package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;
import com.silesbonilla.walletservice.model.TransactionType;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;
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

import static com.silesbonilla.walletservice.service.WalletServiceTest.Data.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @InjectMocks
    private WalletService walletService;

    @Mock
    private WalletAccountRepository walletAccountRepository;
    
    @Mock
    private TransactionRepository transactionRepository;

    private WalletAccount testWalletAccount;
    private WalletAccountEntity testWalletAccountEntity;
    private List<Transaction> testTransactions;

    @BeforeEach
    void setUp() {
        testWalletAccount = newWalletAccount(testBalance);
        testWalletAccountEntity = newWalletAccountEntity(testBalance);
        testTransactions = newTestTransactions();
    }
    @Test
    void getBalance_ShouldReturnAccount_WhenAccountExists() {
        // Given
        when(walletAccountRepository.findProjectedById(testAccountId)).thenReturn(Optional.of(testWalletAccount));

        // When
        Balance result = walletService.getWalletAccountBalance(testAccountId);

        // Then
        assertNotNull(result);
        assertEquals(testCurrency.toString(), result.currency());
        assertEquals(testBalance, result.balance());
        
        verify(walletAccountRepository).findProjectedById(testAccountId);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountDoesNotExist() {
        // Given
        String nonExistentAccountId = "nonexistent";
        when(walletAccountRepository.findProjectedById(nonExistentAccountId)).thenReturn(Optional.empty());

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getWalletAccountBalance(nonExistentAccountId);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id %s not found".formatted(nonExistentAccountId), exception.getReason());
        
        verify(walletAccountRepository).findProjectedById(nonExistentAccountId);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountIdIsNull() {
        
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getWalletAccountBalance(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getBalance_ShouldThrowResponseStatusException_WhenAccountIdIsEmpty() {

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getWalletAccountBalance("");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void createAccount_ShouldReturnCreatedAccount_WhenRequestIsValid() {
        // Given
        WalletAccount inputAccount = new WalletAccount(
            null, 
            testUserId,
            testCurrency,
            testBalance,
            null,
            null
        );
        
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenReturn(testWalletAccountEntity);

        // When
        WalletAccount result = walletService.createAccount(inputAccount);

        // Then
        assertNotNull(result);
        assertEquals(testAccountId, result.id());
        assertEquals(testUserId, result.userId());
        assertEquals(testCurrency, result.currency());
        assertEquals(testBalance, result.balance());
        
        verify(walletAccountRepository).save(any(WalletAccountEntity.class));
    }

    @Test
    void createAccount_ShouldReturnCreatedAccountWithZeroBalance_WhenBalanceIsNull() {
        // Given
        WalletAccount inputAccount = new WalletAccount(
            null,
            testUserId,
            testCurrency,
            null,
            null,
            null
        );
        
        WalletAccountEntity expectedEntity = new WalletAccountEntity(
            testAccountId,
            testUserId,
            testCurrency,
            BigDecimal.ZERO
        );
        
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenReturn(expectedEntity);

        // When
        WalletAccount result = walletService.createAccount(inputAccount);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.balance());
        
        verify(walletAccountRepository).save(any(WalletAccountEntity.class));
    }

    @Test
    void createAccount_ShouldThrowException_WhenUserIdIsNull() {
        // Given
        WalletAccount inputAccount = new WalletAccount(
            null,
            null,
            testCurrency,
            testBalance,
            null,
            null
        );

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.createAccount(inputAccount);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void createAccount_ShouldThrowException_WhenUserIdIsEmpty() {
        // Given
        WalletAccount inputAccount = new WalletAccount(
            null,
            "",
            testCurrency,
            testBalance,
            null,
            null
        );

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.createAccount(inputAccount);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void createAccount_ShouldThrowException_WhenUserIdIsBlank() {
        // Given
        WalletAccount inputAccount = new WalletAccount(
            null,
            "   ",
            testCurrency,
            testBalance,
            null,
            null
        );

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.createAccount(inputAccount);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void createAccount_ShouldThrowException_WhenCurrencyIsNull() {
        // Given
        WalletAccount inputAccount = new WalletAccount(
            null,
            testUserId,
            null,
            testBalance,
            null,
            null
        );

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.createAccount(inputAccount);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Currency is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void createAccount_ShouldThrowException_WhenBalanceIsNegative() {
        // Given
        WalletAccount inputAccount = new WalletAccount(
            null,
            testUserId,
            testCurrency,
            BigDecimal.valueOf(-100.00),
            null,
            null
        );

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.createAccount(inputAccount);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Initial balance cannot be negative", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getTransactions_ShouldReturnTransactions_WhenAccountExists() {
        // Given
        when(transactionRepository.findProjectedByWalletAccountId(testAccountId))
                .thenReturn(testTransactions);

        // When
        List<Transaction> result = walletService.getTransactions(testAccountId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("transaction1", result.get(0).transactionId());
        assertEquals("transaction2", result.get(1).transactionId());
        
        verify(transactionRepository).findProjectedByWalletAccountId(testAccountId);
    }

    @Test
    void getTransactions_ShouldReturnEmptyList_WhenNoTransactionsExist() {
        // Given
        when(transactionRepository.findProjectedByWalletAccountId(testAccountId))
                .thenReturn(Arrays.asList());

        // When
        List<Transaction> result = walletService.getTransactions(testAccountId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(transactionRepository).findProjectedByWalletAccountId(testAccountId);
    }

    @Test
    void getTransactions_ShouldThrowException_WhenAccountIdIsNull() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getTransactions(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getTransactions_ShouldThrowException_WhenAccountIdIsEmpty() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getTransactions("");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getUserBalances_ShouldReturnBalances_WhenUserExists() {
        // Given
        when(walletAccountRepository.findProjectedAllByUserId(testUserId))
                .thenReturn(List.of(testWalletAccount));

        // When
        List<Balance> result = walletService.getUserBalances(testUserId);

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
        List<Balance> result = walletService.getUserBalances(testUserId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(walletAccountRepository).findProjectedAllByUserId(testUserId);
    }

    @Test
    void getUserBalances_ShouldThrowException_WhenUserIdIsNull() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getUserBalances(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getUserBalances_ShouldThrowException_WhenUserIdIsEmpty() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getUserBalances("");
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
        List<Transaction> result = walletService.getUserTransactions(testUserId);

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
        List<Transaction> result = walletService.getUserTransactions(testUserId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(walletAccountRepository).findProjectedAllByUserId(testUserId);
    }

    @Test
    void getUserTransactions_ShouldThrowException_WhenUserIdIsNull() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getUserTransactions(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getUserTransactions_ShouldThrowException_WhenUserIdIsEmpty() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.getUserTransactions("");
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
        final Balance testAccountBalance = new Balance(testCurrency.toString(), testBalance);
        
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
        static WalletAccountEntity newWalletAccountEntity(BigDecimal balance) {
            return new WalletAccountEntity(testAccountId, testUserId, testCurrency, balance);
        }
        static WalletAccount newWalletAccount(BigDecimal balance) {
            return new WalletAccount(testAccountId, testUserId, testCurrency, balance, LocalDateTime.now(), LocalDateTime.now());
        }
    }
}
