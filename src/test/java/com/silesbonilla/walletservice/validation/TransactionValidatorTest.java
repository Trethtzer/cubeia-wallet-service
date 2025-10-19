package com.silesbonilla.walletservice.validation;

import com.silesbonilla.walletservice.model.TransactionRequest;
import com.silesbonilla.walletservice.model.TransactionType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TransactionValidatorTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // ========== DEPOSIT VALIDATION TESTS ==========

    @Test
    void validateDeposit_ShouldPass_WhenValid() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            "account123",
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Deposit money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void validateDeposit_ShouldFail_WhenAccountIdIsNull() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            null,
            null,
            null,
            BigDecimal.valueOf(100.00),
            "Deposit money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("Account ID is required for DEPOSIT transactions", violation.getMessage());
        assertEquals("accountId", violation.getPropertyPath().toString());
    }

    @Test
    void validateDeposit_ShouldFail_WhenFromAccountIdIsNotNull() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            "account123",
            "fromAccount",
            null,
            BigDecimal.valueOf(100.00),
            "Deposit money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("From Account ID must be null for DEPOSIT transactions", violation.getMessage());
        assertEquals("fromAccountId", violation.getPropertyPath().toString());
    }

    @Test
    void validateDeposit_ShouldFail_WhenToAccountIdIsNotNull() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            "account123",
            null,
            "toAccount",
            BigDecimal.valueOf(100.00),
            "Deposit money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("To Account ID must be null for DEPOSIT transactions", violation.getMessage());
        assertEquals("toAccountId", violation.getPropertyPath().toString());
    }

    // ========== WITHDRAWAL VALIDATION TESTS ==========

    @Test
    void validateWithdrawal_ShouldPass_WhenValid() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            "account123",
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Withdraw money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void validateWithdrawal_ShouldFail_WhenAccountIdIsNull() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.WITHDRAWAL,
            null,
            null,
            null,
            BigDecimal.valueOf(50.00),
            "Withdraw money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("Account ID is required for WITHDRAWAL transactions", violation.getMessage());
        assertEquals("accountId", violation.getPropertyPath().toString());
    }

    // ========== TRANSFER VALIDATION TESTS ==========

    @Test
    void validateTransfer_ShouldPass_WhenValid() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.TRANSFER,
            null,
            "fromAccount123",
            "toAccount456",
            BigDecimal.valueOf(200.00),
            "Transfer money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void validateTransfer_ShouldFail_WhenFromAccountIdIsNull() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.TRANSFER,
            null,
            null,
            "toAccount456",
            BigDecimal.valueOf(200.00),
            "Transfer money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("From Account ID is required for TRANSFER transactions", violation.getMessage());
        assertEquals("fromAccountId", violation.getPropertyPath().toString());
    }

    @Test
    void validateTransfer_ShouldFail_WhenToAccountIdIsNull() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.TRANSFER,
            null,
            "fromAccount123",
            null,
            BigDecimal.valueOf(200.00),
            "Transfer money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("To Account ID is required for TRANSFER transactions", violation.getMessage());
        assertEquals("toAccountId", violation.getPropertyPath().toString());
    }

    @Test
    void validateTransfer_ShouldFail_WhenFromAndToAccountIdsAreSame() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.TRANSFER,
            null,
            "account123",
            "account123",
            BigDecimal.valueOf(200.00),
            "Transfer money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("From Account ID and To Account ID must be different for TRANSFER transactions", violation.getMessage());
        assertEquals("toAccountId", violation.getPropertyPath().toString());
    }

    @Test
    void validateTransfer_ShouldFail_WhenAccountIdIsNotNull() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.TRANSFER,
            "account123",
            "fromAccount123",
            "toAccount456",
            BigDecimal.valueOf(200.00),
            "Transfer money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("Account ID must be null for TRANSFER transactions", violation.getMessage());
        assertEquals("accountId", violation.getPropertyPath().toString());
    }

    // ========== BASIC VALIDATION TESTS ==========

    @Test
    void validate_ShouldFail_WhenAmountIsNegative() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            "account123",
            null,
            null,
            BigDecimal.valueOf(-100.00),
            "Deposit money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("Amount must be positive", violation.getMessage());
        assertEquals("amount", violation.getPropertyPath().toString());
    }

    @Test
    void validate_ShouldFail_WhenAmountIsZero() {
        // Given
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            "account123",
            null,
            null,
            BigDecimal.ZERO,
            "Deposit money"
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("Amount must be positive", violation.getMessage());
        assertEquals("amount", violation.getPropertyPath().toString());
    }

    @Test
    void validate_ShouldFail_WhenDescriptionIsTooLong() {
        // Given
        String longDescription = "a".repeat(141); // 141 characters
        TransactionRequest transaction = new TransactionRequest(
            TransactionType.DEPOSIT,
            "account123",
            null,
            null,
            BigDecimal.valueOf(100.00),
            longDescription
        );

        // When
        Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<TransactionRequest> violation = violations.iterator().next();
        assertEquals("Description cannot exceed 140 characters", violation.getMessage());
        assertEquals("description", violation.getPropertyPath().toString());
    }
}
