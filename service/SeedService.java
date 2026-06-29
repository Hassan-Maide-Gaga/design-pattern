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
        log.info("🚀 Démarrage du seeding avec {} wallets et {} événements chacun", numWallets, eventsPerWallet);

        List<Wallet> wallets = new ArrayList<>();

        for (int i = 0; i < numWallets; i++) {
            String phoneNumber = String.format("+22177%07d", 1000000 + i);
            String email = String.format("user%d@example.com", i);
            BigDecimal initialBalance = BigDecimal.valueOf(random.nextInt(100000) + 10000);
            String code = "WLT-" + String.format("%07d", i + 1);

            Wallet wallet = Wallet.builder()
                    .code(code)
                    .phoneNumber(phoneNumber)
                    .email(email)
                    .balance(initialBalance)
                    .currency("XOF")
                    .build();

            Wallet savedWallet = walletRepository.save(wallet);
            wallets.add(savedWallet);

            Transaction initialDeposit = transactionFactory.createDeposit(
                    savedWallet,
                    initialBalance,
                    "💰 Dépôt initial à la création"
            );
            transactionRepository.save(initialDeposit);

            log.info("✅ Wallet créé: {} - Téléphone: {}", savedWallet.getCode(), savedWallet.getPhoneNumber());
        }

        for (Wallet wallet : wallets) {
            generateTransactions(wallet, eventsPerWallet);
        }

        int maxFactureWallets = Math.min(5, wallets.size());
        for (int i = 0; i < maxFactureWallets; i++) {
            generateFactures(wallets.get(i));
        }

        log.info("🎉 Seeding terminé avec succès ! {} wallets créés", wallets.size());
        return CompletableFuture.completedFuture(
                String.format("Seeding terminé avec %d wallets et %d transactions par wallet",
                        numWallets, eventsPerWallet)
        );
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
                            "💳 Dépôt automatique #" + i
                    );
                    break;
                case WITHDRAWAL:
                    BigDecimal fee = BigDecimal.valueOf(amount.doubleValue() * 0.01);
                    transaction = transactionFactory.createWithdrawal(
                            wallet,
                            amount,
                            fee.min(BigDecimal.valueOf(5000)),
                            "🏧 Retrait automatique #" + i
                    );
                    break;
                case TRANSFER:
                    transaction = transactionFactory.createTransfer(
                            wallet,
                            wallet,
                            amount,
                            "🔄 Transfert interne #" + i
                    );
                    break;
                case PAYMENT:
                    String service = random.nextBoolean() ? "ISM" : "WOYAFAL";
                    transaction = transactionFactory.createPayment(
                            wallet,
                            amount,
                            service,
                            "FAC-" + System.currentTimeMillis() + "-" + i,
                            "📱 Paiement " + service + " #" + i
                    );
                    break;
                default:
                    transaction = transactionFactory.createDeposit(wallet, amount, "📦 Défaut #" + i);
            }

            if (transaction != null) {
                transaction.setTransactionDate(LocalDateTime.now().minusDays(random.nextInt(30)));
                transactionRepository.save(transaction);
            }
        }
    }

    private void generateFactures(Wallet wallet) {
        String[] services = {"ISM", "WOYAFAL", "SENELEC", "SONATEL"};
        String[] periods = {"2026-06", "2026-07", "2026-08"};

        for (int i = 0; i < 5; i++) {
            String service = services[random.nextInt(services.length)];
            String period = periods[random.nextInt(periods.length)];
            BigDecimal amount = BigDecimal.valueOf(random.nextInt(10000) + 2000);
            LocalDate dueDate = LocalDate.now().plusDays(random.nextInt(30));

            Facture facture = Facture.builder()
                    .reference("FAC-" + service + "-" + wallet.getCode() + "-" + i)
                    .walletCode(wallet.getCode())
                    .serviceName(service)
                    .amount(amount)
                    .dueDate(dueDate)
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