package com.silesbonilla.walletservice.repository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.silesbonilla.walletservice.model.TransactionEntity;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {
    @Transactional(readOnly = true)
    Optional<Transaction> findProjectedByTransactionId(String transactionId);
    
    @Transactional(readOnly = true)
    List<Transaction> findProjectedByWalletAccountId(String walletAccountId);
}
