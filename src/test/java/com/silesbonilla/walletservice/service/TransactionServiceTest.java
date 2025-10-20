package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.model.TransactionEntity;
import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.TransactionType;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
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

import static com.silesbonilla.walletservice.service.TransactionServiceTest.Data.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @InjectMocks
    private TransactionService transactionService;

    @Mock
    private WalletAccountRepository walletAccountRepository;
    
    @Mock
    private TransactionRepository transactionRepository;

    private WalletAccountEntity testWalletAccountEntity;
    private List<Transaction> testTransactions;

    @BeforeEach
    void setUp() {
        testWalletAccountEntity = newWalletAccountEntity(testBalance);
        testTransactions = newTestTransactions();
    }

    @Test
    void getAccountTransactions_ShouldReturnTransactions_WhenAccountExists() {
        // Given
        when(transactionRepository.findProjectedByWalletAccountId(testAccountId))
                .thenReturn(testTransactions);

        // When
        List<Transaction> result = transactionService.getAccountTransactions(testAccountId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("transaction1", result.get(0).transactionId());
        assertEquals("transaction2", result.get(1).transactionId());
        
        verify(transactionRepository).findProjectedByWalletAccountId(testAccountId);
    }

    @Test
    void getAccountTransactions_ShouldReturnEmptyList_WhenNoTransactionsExist() {
        // Given
        when(transactionRepository.findProjectedByWalletAccountId(testAccountId))
                .thenReturn(Arrays.asList());

        // When
        List<Transaction> result = transactionService.getAccountTransactions(testAccountId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(transactionRepository).findProjectedByWalletAccountId(testAccountId);
    }

    @Test
    void getAccountTransactions_ShouldThrowException_WhenAccountIdIsNull() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            transactionService.getAccountTransactions(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getAccountTransactions_ShouldThrowException_WhenAccountIdIsEmpty() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            transactionService.getAccountTransactions("");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(transactionRepository);
    }

    // ==================== DEPOSIT TESTS ====================

    @Test
    void deposit_ShouldReturnTransaction_WhenRequestIsValid() {
        // Given
        TransactionRequest request = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Test deposit"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(newTransactionEntity(request));

        // When
        Transaction result = transactionService.deposit(request);

        // Then
        assertNotNull(result);
        assertEquals(testAccountId, result.walletAccountId());
        assertEquals(BigDecimal.valueOf(100.00), result.amount());
        assertEquals("Test deposit", result.description());
        assertEquals(TransactionType.DEPOSIT, result.transactionType());
        
        verify(walletAccountRepository).findById(testAccountId);
        verify(walletAccountRepository).save(any(WalletAccountEntity.class));
        verify(transactionRepository).save(any(TransactionEntity.class));
    }

    @Test
    void deposit_ShouldThrowException_WhenAccountNotFound() {
        // Given
        TransactionRequest request = new TransactionRequest(
            TransactionType.DEPOSIT,
            "nonexistent",
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Test deposit"
        );
        
        when(walletAccountRepository.findById("nonexistent"))
                .thenReturn(Optional.empty());

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            transactionService.deposit(request);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id %s not found".formatted("nonexistent"), exception.getReason());
        
        verify(walletAccountRepository).findById("nonexistent");
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void deposit_ShouldUpdateBalanceCorrectly_WhenDepositIsSuccessful() {
        // Given
        BigDecimal initialBalance = BigDecimal.valueOf(1000.00);
        BigDecimal depositAmount = BigDecimal.valueOf(250.00);
        BigDecimal expectedBalance = initialBalance.add(depositAmount);
        
        WalletAccountEntity accountWithInitialBalance = newWalletAccountEntity(initialBalance);
        TransactionRequest request = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            depositAmount,
            "Test deposit"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(accountWithInitialBalance));
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(newTransactionEntity(request));

        // When
        transactionService.deposit(request);

        // Then
        verify(walletAccountRepository).save(argThat(entity -> 
            entity.getBalance().compareTo(expectedBalance) == 0));
    }

    @Test
    void deposit_ShouldHandleConcurrentDeposits_WhenMultipleThreadsDeposit() throws Exception {
        // Given
        int numberOfThreads = 10;
        BigDecimal depositAmount = BigDecimal.valueOf(100.00);
        BigDecimal initialBalance = BigDecimal.valueOf(1000.00);
        
        WalletAccountEntity accountWithInitialBalance = newWalletAccountEntity(initialBalance);
        TransactionRequest request = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            depositAmount,
            "Concurrent deposit"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(accountWithInitialBalance));
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(newTransactionEntity(request));

        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        List<CompletableFuture<Transaction>> futures = new java.util.ArrayList<>();

        // When
        for (int i = 0; i < numberOfThreads; i++) {
            CompletableFuture<Transaction> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return transactionService.deposit(request);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, executor);
            futures.add(future);
        }

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0]));
        
        allFutures.get(5, TimeUnit.SECONDS);

        // Then
        assertEquals(numberOfThreads, futures.size());
        for (CompletableFuture<Transaction> future : futures) {
            assertTrue(future.isDone());
            assertNotNull(future.get());
        }
        
        executor.shutdown();
    }

    // ==================== WITHDRAWAL TESTS ====================

    @Test
    void withdrawal_ShouldReturnTransaction_WhenRequestIsValid() {
        // Given
        TransactionRequest request = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Test withdrawal"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(newTransactionEntity(request));

        // When
        Transaction result = transactionService.withdrawal(request);

        // Then
        assertNotNull(result);
        assertEquals(testAccountId, result.walletAccountId());
        assertEquals(BigDecimal.valueOf(50.00), result.amount());
        assertEquals("Test withdrawal", result.description());
        assertEquals(TransactionType.WITHDRAWAL, result.transactionType());
        
        verify(walletAccountRepository).findById(testAccountId);
        verify(walletAccountRepository).save(any(WalletAccountEntity.class));
        verify(transactionRepository).save(any(TransactionEntity.class));
    }

    @Test
    void withdrawal_ShouldThrowException_WhenInsufficientBalance() {
        // Given
        TransactionRequest request = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(2000.00), // More than available balance
            "Test withdrawal"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            transactionService.withdrawal(request);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Insufficient balance", exception.getReason());
        
        verify(walletAccountRepository).findById(testAccountId);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void withdrawal_ShouldThrowException_WhenAccountNotFound() {
        // Given
        TransactionRequest request = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            "nonexistent",
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Test withdrawal"
        );
        
        when(walletAccountRepository.findById("nonexistent"))
                .thenReturn(Optional.empty());

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            transactionService.withdrawal(request);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id %s not found".formatted("nonexistent"), exception.getReason());
        
        verify(walletAccountRepository).findById("nonexistent");
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void withdrawal_ShouldUpdateBalanceCorrectly_WhenWithdrawalIsSuccessful() {
        // Given
        BigDecimal initialBalance = BigDecimal.valueOf(1000.00);
        BigDecimal withdrawalAmount = BigDecimal.valueOf(250.00);
        BigDecimal expectedBalance = initialBalance.subtract(withdrawalAmount);
        
        WalletAccountEntity accountWithInitialBalance = newWalletAccountEntity(initialBalance);
        TransactionRequest request = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            withdrawalAmount,
            "Test withdrawal"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(accountWithInitialBalance));
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(newTransactionEntity(request));

        // When
        transactionService.withdrawal(request);

        // Then
        verify(walletAccountRepository).save(argThat(entity -> 
            entity.getBalance().compareTo(expectedBalance) == 0));
    }

    @Test
    void withdrawal_ShouldHandleConcurrentWithdrawals_WhenMultipleThreadsWithdraw() throws Exception {
        // Given
        int numberOfThreads = 5;
        BigDecimal withdrawalAmount = BigDecimal.valueOf(100.00);
        BigDecimal initialBalance = BigDecimal.valueOf(1000.00);
        
        WalletAccountEntity accountWithInitialBalance = newWalletAccountEntity(initialBalance);
        TransactionRequest request = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            withdrawalAmount,
            "Concurrent withdrawal"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(accountWithInitialBalance));
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(newTransactionEntity(request));

        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        List<CompletableFuture<Transaction>> futures = new java.util.ArrayList<>();

        // When
        for (int i = 0; i < numberOfThreads; i++) {
            CompletableFuture<Transaction> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return transactionService.withdrawal(request);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, executor);
            futures.add(future);
        }

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0]));
        
        allFutures.get(5, TimeUnit.SECONDS);

        // Then
        assertEquals(numberOfThreads, futures.size());
        for (CompletableFuture<Transaction> future : futures) {
            assertTrue(future.isDone());
            assertNotNull(future.get());
        }
        
        executor.shutdown();
    }

    @Test
    void withdrawal_ShouldAllowWithdrawalUpToExactBalance() {
        // Given
        BigDecimal exactBalance = BigDecimal.valueOf(500.00);
        WalletAccountEntity accountWithExactBalance = newWalletAccountEntity(exactBalance);
        TransactionRequest request = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            exactBalance, // Withdraw exact balance
            "Full balance withdrawal"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(accountWithExactBalance));
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(newTransactionEntity(request));

        // When
        Transaction result = transactionService.withdrawal(request);

        // Then
        assertNotNull(result);
        assertEquals(exactBalance, result.amount());
        verify(walletAccountRepository).save(argThat(entity -> 
            entity.getBalance().compareTo(BigDecimal.ZERO) == 0));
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
        
        static WalletAccountEntity newWalletAccountEntity(BigDecimal balance) {
            return new WalletAccountEntity(testAccountId, testUserId, testCurrency, balance);
        }
        
        static TransactionEntity newTransactionEntity(TransactionRequest request) {
            return new TransactionEntity(
                "transaction-id",
                request.accountId(),
                request.amount(),
                request.description(),
                LocalDateTime.now(),
                request.type()
            );
        }
        
        static TransactionEntity newTestTransactionEntity() {
            return new TransactionEntity(
                "transaction-id",
                testAccountId,
                BigDecimal.valueOf(100.00),
                "Test transaction",
                LocalDateTime.now(),
                TransactionType.DEPOSIT
            );
        }
    }
}