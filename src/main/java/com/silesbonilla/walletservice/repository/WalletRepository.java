package com.silesbonilla.walletservice.repository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.silesbonilla.walletservice.model.WalletAccount;

@Repository
public interface WalletRepository extends JpaRepository<WalletAccount, String> {
    Optional<WalletAccount> findById(String id);
    List<WalletAccount> findAllByUserId(String userId);
}
