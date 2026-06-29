package com.badwallet.api.service;

import com.badwallet.api.model.entity.Facture;
import com.badwallet.api.model.entity.Transaction;
import com.badwallet.api.model.entity.Wallet;
import com.badwallet.api.model.enums.TransactionType;
import com.badwallet.api.repository.FactureRepository;
import com.badwallet.api.repository.TransactionRepository;
import com.badwallet.api.repository.WalletRepository;
import com.badwallet.api.service.factory.TransactionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeedService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final FactureRepository factureRepository;
    private final TransactionFactory transactionFactory;
    private final Random random = new Random();

    @Async
    @Transactional
    public CompletableFuture<String> seedDatabase(int numWallets, int eventsPerWallet) {
        log.info("Démarrage du seeding avec {} wallets et {} événements chacun", numWallets, eventsPerWallet);

        List<Wallet> wallets = new ArrayList<>();

        // Créer les wallets
        for (int i = 0; i < numWallets; i++) {
            String phoneNumber = String.format("+22177%07d", 1000000 + i);
            String email = String.format("user%d@example.com", i);
            BigDecimal initialBalance = BigDecimal.valueOf(random.nextInt(100000) + 10000);

            Wallet wallet = Wallet.builder()
                    .code("WLT-" + String.format("%07d", i + 1))
                    .phoneNumber(phoneNumber)
                    .email(email)
                    .balance(initialBalance)
                    .currency("XOF")
                    .build();

            Wallet savedWallet = walletRepository.save(wallet);
            wallets.add(savedWallet);

            // Transaction initiale
            Transaction initialDeposit = transactionFactory.createDeposit(
                    savedWallet,
                    initialBalance,
                    "Dépôt initial"
            );
            transactionRepository.save(initialDeposit);

            log.info("Wallet créé: {}", savedWallet.getCode());
        }

        // Générer des transactions pour chaque wallet
        for (Wallet wallet : wallets) {
            generateTransactions(wallet, eventsPerWallet);
        }

        // Générer des factures pour certains wallets
        for (int i = 0; i < Math.min(5, wallets.size()); i++) {
            generateFactures(wallets.get(i));
        }

        log.info("Seeding terminé avec succès");
        return CompletableFuture.completedFuture("Seeding terminé avec " + numWallets + " wallets et " + eventsPerWallet + " transactions par wallet");
    }

    private void generateTransactions(Wallet wallet, int count) {
        TransactionType[] types = TransactionType.values();

        for (int i = 0; i < count; i++) {
            TransactionType type = types[random.nextInt(types.length)];
            BigDecimal amount = BigDecimal.valueOf(random.nextInt(5000) + 100);

            Transaction transaction;
            switch (type) {
                case DEPOSIT:
                    transaction = transactionFactory.createDeposit(
                            wallet,
                            amount,
                            "Dépôt automatique #" + i
                    );
                    break;
                case WITHDRAWAL:
                    BigDecimal fee = BigDecimal.valueOf(amount.doubleValue() * 0.01);
                    transaction = transactionFactory.createWithdrawal(
                            wallet,
                            amount,
                            fee.min(BigDecimal.valueOf(5000)),
                            "Retrait automatique #" + i
                    );
                    break;
                case TRANSFER:
                    transaction = transactionFactory.createTransfer(
                            wallet,
                            wallet, // Même wallet pour simplifier
                            amount,
                            "Transfert interne #" + i
                    );
                    break;
                case PAYMENT:
                    transaction = transactionFactory.createPayment(
                            wallet,
                            amount,
                            random.nextBoolean() ? "ISM" : "WOYAFAL",
                            "FAC-" + System.currentTimeMillis(),
                            "Paiement automatique #" + i
                    );
                    break;
                default:
                    transaction = transactionFactory.createDeposit(wallet, amount, "Défaut #" + i);
            }

            // Modifier la date pour avoir des transactions sur plusieurs jours
            transaction.setTransactionDate(LocalDateTime.now().minusDays(random.nextInt(30)));
            transactionRepository.save(transaction);
        }
    }

    private void generateFactures(Wallet wallet) {
        String[] services = {"ISM", "WOYAFAL", "SENELEC", "SONATEL"};
        String[] months = {"2026-06", "2026-07", "2026-08"};

        for (int i = 0; i < 5; i++) {
            String service = services[random.nextInt(services.length)];
            String period = months[random.nextInt(months.length)];
            BigDecimal amount = BigDecimal.valueOf(random.nextInt(10000) + 2000);

            Facture facture = Facture.builder()
                    .reference("FAC-" + service + "-" + wallet.getCode() + "-" + i)
                    .walletCode(wallet.getCode())
                    .serviceName(service)
                    .amount(amount)
                    .dueDate(LocalDate.now().plusDays(random.nextInt(30)))
                    .period(period)
                    .paid(random.nextBoolean())
                    .build();

            if (facture.isPaid()) {
                facture.setPaidDate(LocalDate.now().minusDays(random.nextInt(20)));
            }

            factureRepository.save(facture);
        }
    }
}