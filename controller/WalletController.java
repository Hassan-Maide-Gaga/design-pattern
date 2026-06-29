package com.badwallet.api.controller;

import com.badwallet.api.model.dto.PaymentRequest;
import com.badwallet.api.model.dto.TransactionRequest;
import com.badwallet.api.model.dto.WalletRequest;
import com.badwallet.api.model.dto.WalletResponse;
import com.badwallet.api.model.entity.Transaction;
import com.badwallet.api.service.WalletService;
import com.badwallet.api.service.external.PaymentServiceClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Tag(name = "Gestion des portefeuilles", description = "Endpoints pour la gestion des wallets")
public class WalletController {

    private final WalletService walletService;
    private final PaymentServiceClient paymentServiceClient;

    // 1.1 Seeder la base de données (Async)
    @PostMapping("/seed")
    @Operation(summary = "Seeder la base de données avec des wallets et transactions")
    public ResponseEntity<String> seedDatabase(
            @RequestParam(defaultValue = "10") int numWallets,
            @RequestParam(defaultValue = "100") int eventsPerWallet) {

        // Appel asynchrone au service de seeding
        // Implémentation à faire dans un service séparé
        return ResponseEntity.ok("Seeding démarré avec " + numWallets + " wallets et " + eventsPerWallet + " transactions par wallet");
    }

    // 1.2 Créer un nouveau portefeuille
    @PostMapping
    @Operation(summary = "Créer un nouveau portefeuille")
    public ResponseEntity<WalletResponse> createWallet(@Valid @RequestBody WalletRequest request) {
        WalletResponse response = walletService.createWallet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 1.3 Lister tous les portefeuilles (Paginé)
    @GetMapping
    @Operation(summary = "Lister tous les portefeuilles avec pagination")
    public ResponseEntity<Page<WalletResponse>> listWallets(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(walletService.listWallets(pageable));
    }

    // 1.4 Consulter un portefeuille par numéro de téléphone
    @GetMapping("/{phoneNumber}")
    @Operation(summary = "Consulter un portefeuille par numéro de téléphone")
    public ResponseEntity<WalletResponse> getWalletByPhone(@PathVariable String phoneNumber) {
        // Implémentation à ajouter dans WalletService
        return ResponseEntity.ok(null);
    }

    // 1.5 Consulter uniquement le solde à jour
    @GetMapping("/{phoneNumber}/balance")
    @Operation(summary = "Consulter le solde d'un portefeuille")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable String phoneNumber) {
        BigDecimal balance = walletService.getBalance(phoneNumber);
        return ResponseEntity.ok(Map.of(
                "phoneNumber", phoneNumber,
                "balance", balance
        ));
    }

    // 1.6 Effectuer un Dépôt
    @PostMapping("/{walletId}/deposit")
    @Operation(summary = "Effectuer un dépôt sur un portefeuille")
    public ResponseEntity<WalletResponse> deposit(
            @PathVariable Long walletId,
            @RequestBody Map<String, Object> request) {

        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String paymentMethod = request.get("paymentMethod").toString();

        WalletResponse response = walletService.deposit(walletId, amount, paymentMethod);
        return ResponseEntity.ok(response);
    }

    // 1.7 Effectuer un Retrait
    @PostMapping("/withdraw")
    @Operation(summary = "Effectuer un retrait avec frais de 1% (max 5000 CFA)")
    public ResponseEntity<WalletResponse> withdraw(@RequestBody Map<String, Object> request) {
        String phoneNumber = request.get("phoneNumber").toString();
        BigDecimal amount = new BigDecimal(request.get("amount").toString());

        WalletResponse response = walletService.withdraw(phoneNumber, amount);
        return ResponseEntity.ok(response);
    }

    // 1.8 Effectuer un Transfert entre deux portefeuilles
    @PostMapping("/transfer")
    @Operation(summary = "Effectuer un transfert entre deux portefeuilles")
    public ResponseEntity<Void> transfer(@RequestBody Map<String, Object> request) {
        String senderPhone = request.get("senderPhone").toString();
        String receiverPhone = request.get("receiverPhone").toString();
        BigDecimal amount = new BigDecimal(request.get("amount").toString());

        walletService.transfer(senderPhone, receiverPhone, amount);
        return ResponseEntity.ok().build();
    }

    // 1.9 Payer une facture du mois en cours
    @PostMapping("/pay")
    @Operation(summary = "Payer une facture via payment-service externe")
    public ResponseEntity<Map<String, Object>> payInvoice(@RequestBody PaymentRequest request) {
        // Appel au payment-service avec Circuit Breaker
        var response = paymentServiceClient.processPayment(request);
        return ResponseEntity.ok(Map.of(
                "success", response.isSuccess(),
                "message", response.getMessage(),
                "reference", response.getReference()
        ));
    }

    // 1.10 Payer des factures spécifiques
    @PostMapping("/pay-factures")
    @Operation(summary = "Payer des factures spécifiques")
    public ResponseEntity<Void> paySpecificFactures(@RequestBody Map<String, Object> request) {
        // Implémentation des paiements de factures spécifiques
        return ResponseEntity.ok().build();
    }

    // 1.11 Consulter l'historique des transactions
    @GetMapping("/{phoneNumber}/transactions")
    @Operation(summary = "Consulter l'historique des transactions")
    public ResponseEntity<Page<Transaction>> getTransactions(
            @PathVariable String phoneNumber,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(walletService.getTransactions(phoneNumber, pageable));
    }
}