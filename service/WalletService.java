package com.badwallet.api.service;

import com.badwallet.api.exception.InsufficientBalanceException;
import com.badwallet.api.exception.WalletNotFoundException;
import com.badwallet.api.model.dto.WalletRequest;
import com.badwallet.api.model.dto.WalletResponse;
import com.badwallet.api.model.entity.Transaction;
import com.badwallet.api.model.entity.Wallet;
import com.badwallet.api.model.enums.TransactionType;
import com.badwallet.api.repository.TransactionRepository;
import com.badwallet.api.repository.WalletRepository;
import com.badwallet.api.service.factory.TransactionFactory;
import com.badwallet.api.service.strategy.WithdrawalFeeStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionFactory transactionFactory;
    private final WithdrawalFeeStrategy feeStrategy;

    public WalletResponse createWallet(WalletRequest request) {
        log.info("Création d'un nouveau wallet pour {}", request.getPhoneNumber());

        if (walletRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException("Un wallet existe déjà pour ce numéro: " + request.getPhoneNumber());
        }

        String code = request.getCode() != null ? request.getCode() : generateWalletCode();
        String currency = request.getCurrency() != null ? request.getCurrency() : "XOF";

        Wallet wallet = Wallet.builder()
                .code(code)
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .balance(request.getInitialBalance())
                .currency(currency)
                .build();

        Wallet savedWallet = walletRepository.save(wallet);

        Transaction initialDeposit = transactionFactory.createDeposit(
                savedWallet,
                request.getInitialBalance(),
                "Dépôt initial à la création"
        );
        transactionRepository.save(initialDeposit);

        log.info("Wallet créé avec le code: {}", savedWallet.getCode());
        return WalletResponse.fromEntity(savedWallet);
    }

    public Page<WalletResponse> listWallets(Pageable pageable) {
        log.info("Listing des wallets page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return walletRepository.findAll(pageable).map(WalletResponse::fromEntity);
    }

    public WalletResponse getWalletByPhone(String phoneNumber) {
        log.info("Consultation du wallet pour: {}", phoneNumber);
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet non trouvé pour: " + phoneNumber));
        return WalletResponse.fromEntity(wallet);
    }

    public BigDecimal getBalance(String phoneNumber) {
        log.info("Consultation du solde pour: {}", phoneNumber);
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet non trouvé pour: " + phoneNumber));
        return wallet.getBalance();
    }

    public WalletResponse deposit(Long walletId, BigDecimal amount, String paymentMethod) {
        log.info("Dépôt de {} sur le wallet {} via {}", amount, walletId, paymentMethod);

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet non trouvé avec ID: " + walletId));

        BigDecimal newBalance = wallet.getBalance().add(amount);
        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        Transaction transaction = transactionFactory.createDeposit(
                wallet,
                amount,
                "Dépôt via " + paymentMethod
        );
        transactionRepository.save(transaction);

        log.info("Dépôt effectué. Nouveau solde: {}", newBalance);
        return WalletResponse.fromEntity(wallet);
    }

    public WalletResponse withdraw(String phoneNumber, BigDecimal amount) {
        log.info("Retrait de {} sur le wallet {}", amount, phoneNumber);

        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet non trouvé pour: " + phoneNumber));

        BigDecimal fee = feeStrategy.calculateFee(amount);
        BigDecimal totalDebit = amount.add(fee);

        if (wallet.getBalance().compareTo(totalDebit) < 0) {
            throw new InsufficientBalanceException(
                    String.format("Solde insuffisant. Solde: %,.0f CFA, Total à débiter: %,.0f CFA (Montant: %,.0f + Frais: %,.0f)",
                            wallet.getBalance(), totalDebit, amount, fee)
            );
        }

        BigDecimal newBalance = wallet.getBalance().subtract(totalDebit);
        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        Transaction transaction = transactionFactory.createWithdrawal(
                wallet,
                amount,
                fee,
                String.format("Retrait de %,.0f CFA (frais: %,.0f CFA)", amount, fee)
        );
        transactionRepository.save(transaction);

        log.info("Retrait effectué. Nouveau solde: {}", newBalance);
        return WalletResponse.fromEntity(wallet);
    }

    @Transactional
    public void transfer(String senderPhone, String receiverPhone, BigDecimal amount) {
        log.info("Transfert de {} de {} vers {}", amount, senderPhone, receiverPhone);

        if (senderPhone.equals(receiverPhone)) {
            throw new IllegalArgumentException("Impossible de transférer vers le même compte");
        }

        Wallet sender = walletRepository.findByPhoneNumber(senderPhone)
                .orElseThrow(() -> new WalletNotFoundException("Expéditeur non trouvé: " + senderPhone));

        Wallet receiver = walletRepository.findByPhoneNumber(receiverPhone)
                .orElseThrow(() -> new WalletNotFoundException("Destinataire non trouvé: " + receiverPhone));

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    String.format("Solde insuffisant. Solde: %,.0f CFA, Montant à transférer: %,.0f CFA",
                            sender.getBalance(), amount)
            );
        }

        // Débiter l'expéditeur
        sender.setBalance(sender.getBalance().subtract(amount));
        walletRepository.save(sender);

        // Créditer le destinataire
        receiver.setBalance(receiver.getBalance().add(amount));
        walletRepository.save(receiver);

        // Transaction pour l'expéditeur
        Transaction senderTransaction = transactionFactory.createTransfer(
                sender,
                receiver,
                amount,
                String.format("Transfert vers %s", receiverPhone)
        );
        transactionRepository.save(senderTransaction);

        // Transaction pour le destinataire (réception)
        Transaction receiverTransaction = Transaction.builder()
                .type(TransactionType.DEPOSIT)
                .wallet(receiver)
                .amount(amount)
                .description(String.format("Réception de %s", senderPhone))
                .fee(BigDecimal.ZERO)
                .recipientPhone(senderPhone)
                .build();
        transactionRepository.save(receiverTransaction);

        log.info("Transfert effectué avec succès");
    }

    public Page<Transaction> getTransactions(String phoneNumber, Pageable pageable) {
        log.info("Consultation des transactions pour: {}", phoneNumber);
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet non trouvé pour: " + phoneNumber));

        return transactionRepository.findByWalletOrderByTransactionDateDesc(wallet, pageable);
    }

    public List<Transaction> getRecentTransactions(String phoneNumber, int limit) {
        log.info("Consultation des {} dernières transactions pour: {}", limit, phoneNumber);
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet non trouvé pour: " + phoneNumber));

        return transactionRepository.findByWalletOrderByTransactionDateDesc(wallet, Pageable.ofSize(limit))
                .getContent();
    }

    private String generateWalletCode() {
        long count = walletRepository.count() + 1;
        return "WLT-" + String.format("%07d", count);
    }
}