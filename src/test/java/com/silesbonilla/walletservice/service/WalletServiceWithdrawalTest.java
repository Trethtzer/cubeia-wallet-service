package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.TransactionEntity;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;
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

import static com.silesbonilla.walletservice.service.WalletServiceWithdrawalTest.Data.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceWithdrawalTest {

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

    // ========== BASIC WITHDRAWAL TESTS ==========

    @Test
    void withdrawal_ShouldReturnTransaction_WhenValidWithdrawal() {
        // Given
        TransactionRequest withdrawalTransaction = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Test withdrawal"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenReturn(testWalletAccountEntity);
        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenReturn(testTransactionEntity);

        // When
        Transaction result = walletService.withdrawal(withdrawalTransaction);

        // Then
        assertNotNull(result);
        assertEquals("transaction1", result.transactionId());
        assertEquals(testAccountId, result.walletAccountId());
        assertEquals(BigDecimal.valueOf(100.00), result.amount());
        assertEquals("Test withdrawal", result.description());
        assertEquals(TransactionType.WITHDRAWAL, result.transactionType());
        
        verify(walletAccountRepository).findById(testAccountId);
        verify(walletAccountRepository).save(any(WalletAccountEntity.class));
        verify(transactionRepository).save(any(TransactionEntity.class));
    }

    @Test
    void withdrawal_ShouldUpdateBalance_WhenValidWithdrawal() {
        // Given
        TransactionRequest withdrawalTransaction = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Balance update test withdrawal"
        );
        
        BigDecimal initialBalance = testWalletAccountEntity.getBalance();
        BigDecimal expectedNewBalance = initialBalance.subtract(BigDecimal.valueOf(50.00));
        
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
        walletService.withdrawal(withdrawalTransaction);

        // Then
        verify(walletAccountRepository).save(argThat(entity -> 
            entity.getBalance().equals(expectedNewBalance)));
    }

    @Test
    void withdrawal_ShouldThrowException_WhenAccountNotFound() {
        // Given
        TransactionRequest withdrawalTransaction = new TransactionRequest(
            TransactionType.WITHDRAWAL,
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
            walletService.withdrawal(withdrawalTransaction);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id nonexistent not found", exception.getReason());
        
        verify(walletAccountRepository).findById("nonexistent");
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void withdrawal_ShouldThrowException_WhenAccountInsufficientBalance() {
        // Given
        TransactionRequest withdrawalTransaction = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(10000.00),
            "Account insufficient balance"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletService.withdrawal(withdrawalTransaction);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Insufficient balance", exception.getReason());
        
        verify(walletAccountRepository).findById(testAccountId);
        verifyNoInteractions(transactionRepository);
    }

    // ========== CONCURRENCY TESTS ==========

    @Test
    void withdrawal_ShouldHandleConcurrentWithdrawals_WhenMultipleThreadsWithdrawal() throws Exception {
        // Given
        TransactionRequest withdrawalTransaction1 = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Concurrent withdrawal 1"
        );
        
        TransactionRequest withdrawalTransaction2 = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(75.00),
            "Concurrent withdrawal 2"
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

        // When - Execute withdrawals concurrently
        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        CompletableFuture<Transaction> future1 = CompletableFuture.supplyAsync(() -> 
            walletService.withdrawal(withdrawalTransaction1), (Executor) executor);
        
        CompletableFuture<Transaction> future2 = CompletableFuture.supplyAsync(() -> 
            walletService.withdrawal(withdrawalTransaction2), (Executor) executor);
        
        // Wait for both to complete
        Transaction result1 = future1.get(5, TimeUnit.SECONDS);
        Transaction result2 = future2.get(5, TimeUnit.SECONDS);
        
        executor.shutdown();

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        
        // Verify that both withdrawals were processed
        verify(walletAccountRepository, atLeast(2)).findById(testAccountId);
        verify(walletAccountRepository, atLeast(2)).save(any(WalletAccountEntity.class));
        verify(transactionRepository, atLeast(2)).save(any(TransactionEntity.class));
    }   

    @Test
    void withdrawal_ShouldHandleOptimisticLockingFailure_WhenConcurrencyConflictOccurs() {
        // Given
        TransactionRequest withdrawalTransaction = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            testAccountId,
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Concurrency test withdrawal"
        );
        
        when(walletAccountRepository.findById(testAccountId))
                .thenReturn(Optional.of(testWalletAccountEntity));
        
        // Simulate optimistic locking failure
        when(walletAccountRepository.save(any(WalletAccountEntity.class)))
                .thenThrow(new OptimisticLockingFailureException("Concurrent modification"));

        // When & Then
        OptimisticLockingFailureException exception = assertThrows(OptimisticLockingFailureException.class, () -> {
            walletService.withdrawal(withdrawalTransaction);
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
            "Test withdrawal",
            LocalDateTime.now(),
            TransactionType.WITHDRAWAL
        );
        }
    }
}
