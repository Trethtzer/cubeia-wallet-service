package com.silesbonilla.walletservice.repository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.silesbonilla.walletservice.model.TransactionEntity;
import com.silesbonilla.walletservice.model.TransactionEntity.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {
    
    Optional<Transaction> findProjectedByTransactionId(String transactionId);
    
    List<Transaction> findProjectedByWalletAccountId(String walletAccountId);

    List<Transaction> findProjectedByWalletAccountIdIn(List<String> walletAccountIds);
}
