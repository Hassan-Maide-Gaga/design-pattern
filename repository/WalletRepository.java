package com.badwallet.api.repository;

import com.badwallet.api.model.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByPhoneNumber(String phoneNumber);

    Optional<Wallet> findByCode(String code);

    boolean existsByPhoneNumber(String phoneNumber);

    @Query("SELECT w.balance FROM Wallet w WHERE w.phoneNumber = :phoneNumber")
    Optional<BigDecimal> findBalanceByPhoneNumber(String phoneNumber);
}