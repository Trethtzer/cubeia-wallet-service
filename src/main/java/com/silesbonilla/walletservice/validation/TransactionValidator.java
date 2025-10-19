package com.silesbonilla.walletservice.validation;

import com.silesbonilla.walletservice.model.Transaction;
import com.silesbonilla.walletservice.model.TransactionType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator implementation for Transaction business rules
 */
public class TransactionValidator implements ConstraintValidator<ValidTransaction, Transaction> {

    @Override
    public boolean isValid(Transaction transaction, ConstraintValidatorContext context) {
        if (transaction == null || transaction.type() == null) {
            return true; // Let @NotNull handle null checks
        }

        TransactionType type = transaction.type();

        // Disable default constraint violation
        context.disableDefaultConstraintViolation();

        switch (type) {
            case DEPOSIT:
                return validateDeposit(transaction, context);
            case WITHDRAWAL:
                return validateWithdrawal(transaction, context);
            case TRANSFER:
                return validateTransfer(transaction, context);
            default:
                context.buildConstraintViolationWithTemplate("Unknown transaction type: " + type)
                        .addConstraintViolation();
                return false;
        }
    }

    private boolean validateDeposit(Transaction transaction, ConstraintValidatorContext context) {
        boolean isValid = true;

        // DEPOSIT: require accountId, fromAccountId and toAccountId must be null
        if (transaction.accountId() == null || transaction.accountId().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Account ID is required for DEPOSIT transactions")
                    .addPropertyNode("accountId")
                    .addConstraintViolation();
            isValid = false;
        }

        if (transaction.fromAccountId() != null) {
            context.buildConstraintViolationWithTemplate("From Account ID must be null for DEPOSIT transactions")
                    .addPropertyNode("fromAccountId")
                    .addConstraintViolation();
            isValid = false;
        }

        if (transaction.toAccountId() != null) {
            context.buildConstraintViolationWithTemplate("To Account ID must be null for DEPOSIT transactions")
                    .addPropertyNode("toAccountId")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }

    private boolean validateWithdrawal(Transaction transaction, ConstraintValidatorContext context) {
        boolean isValid = true;

        // WITHDRAWAL: require accountId, fromAccountId and toAccountId must be null
        if (transaction.accountId() == null || transaction.accountId().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Account ID is required for WITHDRAWAL transactions")
                    .addPropertyNode("accountId")
                    .addConstraintViolation();
            isValid = false;
        }

        if (transaction.fromAccountId() != null) {
            context.buildConstraintViolationWithTemplate("From Account ID must be null for WITHDRAWAL transactions")
                    .addPropertyNode("fromAccountId")
                    .addConstraintViolation();
            isValid = false;
        }

        if (transaction.toAccountId() != null) {
            context.buildConstraintViolationWithTemplate("To Account ID must be null for WITHDRAWAL transactions")
                    .addPropertyNode("toAccountId")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }

    private boolean validateTransfer(Transaction transaction, ConstraintValidatorContext context) {
        boolean isValid = true;

        // TRANSFER: require fromAccountId and toAccountId (must differ), accountId must be null
        if (transaction.fromAccountId() == null || transaction.fromAccountId().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("From Account ID is required for TRANSFER transactions")
                    .addPropertyNode("fromAccountId")
                    .addConstraintViolation();
            isValid = false;
        }

        if (transaction.toAccountId() == null || transaction.toAccountId().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("To Account ID is required for TRANSFER transactions")
                    .addPropertyNode("toAccountId")
                    .addConstraintViolation();
            isValid = false;
        }

        // Check that fromAccountId and toAccountId are different
        if (transaction.fromAccountId() != null && transaction.toAccountId() != null &&
            transaction.fromAccountId().equals(transaction.toAccountId())) {
            context.buildConstraintViolationWithTemplate("From Account ID and To Account ID must be different for TRANSFER transactions")
                    .addPropertyNode("toAccountId")
                    .addConstraintViolation();
            isValid = false;
        }

        if (transaction.accountId() != null) {
            context.buildConstraintViolationWithTemplate("Account ID must be null for TRANSFER transactions")
                    .addPropertyNode("accountId")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }
}
