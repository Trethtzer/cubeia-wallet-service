package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.TransactionEntity;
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
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.silesbonilla.walletservice.service.WalletServiceDepositTest.Data.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceDepositTest {

    @InjectMocks
    private WalletService walletService;

    @Mock
    private WalletAccountRepository walletAccountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    private WalletAccountEntity testWalletAccountEntity;
    private TransactionEntity testTransactionEntity;

    @BeforeEach
    void setUp() {
        testWalletAccountEntity = newWalletAccountEntity(testBalance);
        testTransactionEntity = newTestTransactionEntity();
    }

    // ========== BASIC DEPOSIT TESTS ==========

    @Test
    void deposit_ShouldReturnTransaction_WhenValidDeposit() {
        // Given
        TransactionRequest depositTransaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Test deposit"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenReturn(testWalletAccountEntity);
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(testTransactionEntity);

        // When
        TransactionEntity.Transaction result = walletService.deposit(depositTransaction);

        // Then
        assertNotNull(result);
        assertEquals("transaction1", result.transactionId());
        assertEquals(testAccountId, result.walletAccountId());
        assertEquals(BigDecimal.valueOf(100.00), result.amount());
        assertEquals("Test deposit", result.description());
        assertEquals(TransactionType.DEPOSIT, result.transactionType());
        
        verify(walletAccountRepository).findById(testAccountId);
        verify(walletAccountRepository).save(any(WalletAccountEntity.class));
        verify(transactionRepository).save(any(TransactionEntity.class));
    }

    @Test
    void deposit_ShouldUpdateBalance_WhenValidDeposit() {
        // Given
        TransactionRequest depositTransaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Balance update test"
        );
        
        BigDecimal initialBalance = testWalletAccountEntity.getBalance();
        BigDecimal expectedNewBalance = initialBalance.add(BigDecimal.valueOf(50.00));
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenAnswer(invocation -> {
                    WalletAccountEntity entity = invocation.getArgument(0);
                    assertEquals(expectedNewBalance, entity.getBalance());
                    return entity;
                });
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(testTransactionEntity);

        // When
        walletService.deposit(depositTransaction);

        // Then
        verify(walletAccountRepository).save(argThat(entity -> 
            entity.getBalance().equals(expectedNewBalance)));
    }

    @Test
    void deposit_ShouldThrowException_WhenAccountNotFound() {
        // Given
        TransactionRequest depositTransaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            "nonexistent",
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Account not found"
        );
        
        when(walletAccountRepository.findById("nonexistent"))
                .thenReturn(Optional.empty());

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.deposit(depositTransaction);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id nonexistent not found", exception.getReason());
        
        verify(walletAccountRepository).findById("nonexistent");
        verifyNoInteractions(transactionRepository);
    }

    // ========== CONCURRENCY TESTS ==========

    @Test
    void deposit_ShouldHandleConcurrentDeposits_WhenMultipleThreadsDeposit() throws Exception {
        // Given
        TransactionRequest depositTransaction1 = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Concurrent deposit 1"
        );
        
        TransactionRequest depositTransaction2 = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(75.00),
            "Concurrent deposit 2"
        );
        
        // Mock repository to simulate concurrent access
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenAnswer(invocation -> {
                    // Simulate some processing time
                    Thread.sleep(10);
                    return invocation.getArgument(0);
                });
        
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(testTransactionEntity);

        // When - Execute deposits concurrently
        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        CompletableFuture<TransactionEntity.Transaction> future1 = CompletableFuture.supplyAsync(() -> 
            walletService.deposit(depositTransaction1), (Executor) executor);
        
        CompletableFuture<TransactionEntity.Transaction> future2 = CompletableFuture.supplyAsync(() -> 
            walletService.deposit(depositTransaction2), (Executor) executor);
        
        // Wait for both to complete
        TransactionEntity.Transaction result1 = future1.get(5, TimeUnit.SECONDS);
        TransactionEntity.Transaction result2 = future2.get(5, TimeUnit.SECONDS);
        
        executor.shutdown();

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        
        // Verify that both deposits were processed
        verify(walletAccountRepository, atLeast(2)).findById(testAccountId);
        verify(walletAccountRepository, atLeast(2)).save(any(WalletAccountEntity.class));
        verify(transactionRepository, atLeast(2)).save(any(TransactionEntity.class));
    }

    @Test
    void deposit_ShouldHandleOptimisticLockingFailure_WhenConcurrencyConflictOccurs() {
        // Given
        TransactionRequest depositTransaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Concurrency test"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        
        // Simulate optimistic locking failure
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenThrow(new OptimisticLockingFailureException("Concurrent modification"));

        // When & Then
        OptimisticLockingFailureException exception = assertThrows(OptimisticLockingFailureException.class, () -> {
            walletService.deposit(depositTransaction);
        });

        assertEquals("Concurrent modification", exception.getMessage());
        
        // Verify that the method was called
        verify(walletAccountRepository).findById(testAccountId);
        verify(walletAccountRepository).save(any(WalletAccountEntity.class));
        verifyNoInteractions(transactionRepository);
    }

    interface Data {
        final String testAccountId = "account1";
        final String testUserId = "user1";
        final CurrencyType testCurrency = CurrencyType.USD;
        final BigDecimal testBalance = BigDecimal.valueOf(1000.00);

        static WalletAccountEntity newWalletAccountEntity(BigDecimal balance) {
            return new WalletAccountEntity(testAccountId, testUserId, testCurrency, balance);
        }
        static TransactionEntity newTestTransactionEntity () {
            return new TransactionEntity(
            "transaction1",
            testAccountId,
            BigDecimal.valueOf(100.00),
            "Test deposit",
            LocalDateTime.now(),
            TransactionType.DEPOSIT
        );
        }
    }
}
