package com.badwallet.api.repository;

import com.badwallet.api.model.entity.Transaction;
import com.badwallet.api.model.entity.Wallet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByWalletOrderByTransactionDateDesc(Wallet wallet, Pageable pageable);

    List<Transaction> findByWalletAndTransactionDateBetween(Wallet wallet, LocalDateTime start, LocalDateTime end);
}