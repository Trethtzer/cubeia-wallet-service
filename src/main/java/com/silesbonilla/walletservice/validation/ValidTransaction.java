package com.silesbonilla.walletservice.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation for Transaction business rules:
 * - DEPOSIT: requires accountId, fromAccountId and toAccountId must be null
 * - WITHDRAWAL: requires accountId, fromAccountId and toAccountId must be null  
 * - TRANSFER: requires fromAccountId and toAccountId (must differ), accountId must be null
 */
@Documented
@Constraint(validatedBy = TransactionValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTransaction {
    String message() default "Invalid transaction configuration";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
