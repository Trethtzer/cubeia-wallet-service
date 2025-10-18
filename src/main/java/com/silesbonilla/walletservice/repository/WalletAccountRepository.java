package com.silesbonilla.walletservice.repository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.silesbonilla.walletservice.model.WalletAccountEntity;
import com.silesbonilla.walletservice.model.WalletAccountEntity.WalletAccount;

@Repository
public interface WalletAccountRepository extends JpaRepository<WalletAccountEntity, String> {
    @Transactional(readOnly = true)
    Optional<WalletAccount> findProjectedById(String id);
    
    @Transactional(readOnly = true)
    List<WalletAccount> findProjectedAllByUserId(String userId);
}
