package com.badwallet.api.service;

import com.badwallet.api.model.entity.Transaction;
import com.badwallet.api.model.entity.Wallet;
import com.badwallet.api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public List<Transaction> getTransactionsByWallet(Wallet wallet) {
        return transactionRepository.findByWalletOrderByTransactionDateDesc(wallet, Pageable.unpaged())
                .getContent();
    }

    public List<Transaction> getTransactionsByWalletBetweenDates(Wallet wallet, LocalDateTime start, LocalDateTime end) {
        return transactionRepository.findByWalletAndTransactionDateBetween(wallet, start, end);
    }

    public BigDecimal getTotalAmountByWalletAndType(Wallet wallet, String type) {
        return transactionRepository.findByWalletOrderByTransactionDateDesc(wallet, Pageable.unpaged())
                .getContent()
                .stream()
                .filter(t -> t.getType().name().equals(type))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}