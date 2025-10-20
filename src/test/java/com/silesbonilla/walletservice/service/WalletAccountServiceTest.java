package com.silesbonilla.walletservice.service;

import com.silesbonilla.walletservice.model.Balance;
import com.silesbonilla.walletservice.model.CurrencyType;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
import com.silesbonilla.walletservice.model.WalletAccount;
import com.silesbonilla.walletservice.repository.WalletAccountRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static com.silesbonilla.walletservice.service.WalletAccountServiceTest.Data.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class WalletAccountServiceTest {

    @InjectMocks
    private WalletAccountService walletAccountService;

    @Mock
    private WalletAccountRepository walletAccountRepository;

    private WalletAccount testWalletAccount;
    private WalletAccountEntity testWalletAccountEntity;

    @BeforeEach
    void setUp() {
        testWalletAccount = newWalletAccount(testBalance);
        testWalletAccountEntity = newWalletAccountEntity(testBalance);
    }

    @Test
    void getAccountBalance_ShouldReturnAccount_WhenAccountExists() {
        // Given
        when(walletAccountRepository.findProjectedById(testAccountId)).thenReturn(Optional.of(testWalletAccount));

        // When
        Balance result = walletAccountService.getAccountBalance(testAccountId);

        // Then
        assertNotNull(result);
        assertEquals(testCurrency.toString(), result.currency());
        assertEquals(testBalance, result.balance());
        
        verify(walletAccountRepository).findProjectedById(testAccountId);
    }

    @Test
    void getAccountBalance_ShouldThrowResponseStatusException_WhenAccountDoesNotExist() {
        // Given
        String nonExistentAccountId = "nonexistent";
        when(walletAccountRepository.findProjectedById(nonExistentAccountId)).thenReturn(Optional.empty());

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletAccountService.getAccountBalance(nonExistentAccountId);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Wallet account with id %s not found".formatted(nonExistentAccountId), exception.getReason());
        
        verify(walletAccountRepository).findProjectedById(nonExistentAccountId);
    }

    @Test
    void getAccountBalance_ShouldThrowResponseStatusException_WhenAccountIdIsNull() {
        
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletAccountService.getAccountBalance(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Wallet account id is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getAccountBalance_ShouldThrowResponseStatusException_WhenAccountIdIsEmpty() {

        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletAccountService.getAccountBalance("");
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
        WalletAccount result = walletAccountService.createAccount(inputAccount);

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
        WalletAccount result = walletAccountService.createAccount(inputAccount);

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
            walletAccountService.createAccount(inputAccount);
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
            walletAccountService.createAccount(inputAccount);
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
            walletAccountService.createAccount(inputAccount);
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
            walletAccountService.createAccount(inputAccount);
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
            walletAccountService.createAccount(inputAccount);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Initial balance cannot be negative", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getAccountsByUserId_ShouldReturnAccounts_WhenUserExists() {
        // Given
        when(walletAccountRepository.findProjectedAllByUserId(testUserId))
                .thenReturn(List.of(testWalletAccount));

        // When
        List<WalletAccount> result = walletAccountService.getAccountsByUserId(testUserId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testAccountId, result.get(0).id());
        assertEquals(testUserId, result.get(0).userId());
        assertEquals(testCurrency, result.get(0).currency());
        assertEquals(testBalance, result.get(0).balance());
        
        verify(walletAccountRepository).findProjectedAllByUserId(testUserId);
    }

    @Test
    void getAccountsByUserId_ShouldThrowException_WhenUserIdIsNull() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletAccountService.getAccountsByUserId(null);
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("User ID is required", exception.getReason());
        
        verifyNoInteractions(walletAccountRepository);
    }

    @Test
    void getAccountsByUserId_ShouldThrowException_WhenUserIdIsEmpty() {
        // When & Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            walletAccountService.getAccountsByUserId("");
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
        
        static WalletAccountEntity newWalletAccountEntity(BigDecimal balance) {
            return new WalletAccountEntity(testAccountId, testUserId, testCurrency, balance);
        }
        static WalletAccount newWalletAccount(BigDecimal balance) {
            return new WalletAccount(testAccountId, testUserId, testCurrency, balance, LocalDateTime.now(), LocalDateTime.now());
        }
    }
}
