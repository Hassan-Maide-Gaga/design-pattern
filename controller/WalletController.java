package com.badwallet.api.controller;

import com.badwallet.api.model.dto.WalletRequest;
import com.badwallet.api.model.dto.WalletResponse;
import com.badwallet.api.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Gestion des portefeuilles", description = "Endpoints pour la gestion des wallets")
public class WalletController {

    private final WalletService walletService;

    // ===== FEATURE 2 : CREATE WALLET =====
    @PostMapping
    @Operation(summary = "Créer un nouveau portefeuille")
    public ResponseEntity<WalletResponse> createWallet(@Valid @RequestBody WalletRequest request) {
        log.info("📝 Requête de création de wallet pour {}", request.getPhoneNumber());
        WalletResponse response = walletService.createWallet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ===== FEATURE 3 : LIST WALLETS =====
    @GetMapping
    @Operation(summary = "Lister tous les portefeuilles avec pagination")
    public ResponseEntity<org.springframework.data.domain.Page<WalletResponse>> listWallets(
            @org.springframework.data.web.PageableDefault(size = 10) org.springframework.data.domain.Pageable pageable) {
        log.info("📋 Listing des wallets - Page: {}, Size: {}",
                pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(walletService.listWallets(pageable));
    }

    // ===== FEATURE 4 : GET WALLET =====
    @GetMapping("/{phoneNumber}")
    @Operation(summary = "Consulter un portefeuille par numéro de téléphone")
    public ResponseEntity<WalletResponse> getWalletByPhone(@PathVariable String phoneNumber) {
        log.info("🔍 Consultation du wallet pour: {}", phoneNumber);
        WalletResponse response = walletService.getWalletByPhone(phoneNumber);
        return ResponseEntity.ok(response);
    }

    // ===== FEATURE 5 : GET BALANCE =====
    @GetMapping("/{phoneNumber}/balance")
    @Operation(summary = "Consulter le solde d'un portefeuille")
    public ResponseEntity<java.util.Map<String, Object>> getBalance(@PathVariable String phoneNumber) {
        log.info("💰 Consultation du solde pour: {}", phoneNumber);
        java.math.BigDecimal balance = walletService.getBalance(phoneNumber);
        return ResponseEntity.ok(java.util.Map.of(
                "phoneNumber", phoneNumber,
                "balance", balance,
                "currency", "XOF"
        ));
    }

    // ===== FEATURE 6 : DEPOSIT =====
    @PostMapping("/{walletId}/deposit")
    @Operation(summary = "Effectuer un dépôt sur un portefeuille")
    public ResponseEntity<WalletResponse> deposit(
            @PathVariable Long walletId,
            @RequestBody java.util.Map<String, Object> request) {

        java.math.BigDecimal amount = new java.math.BigDecimal(request.get("amount").toString());
        String paymentMethod = request.get("paymentMethod").toString();

        log.info("💳 Dépôt de {} sur le wallet {} via {}", amount, walletId, paymentMethod);
        WalletResponse response = walletService.deposit(walletId, amount, paymentMethod);
        return ResponseEntity.ok(response);
    }

    // ===== FEATURE 7 : WITHDRAW =====
    @PostMapping("/withdraw")
    @Operation(summary = "Effectuer un retrait avec frais de 1% (max 5000 CFA)")
    public ResponseEntity<WalletResponse> withdraw(@RequestBody java.util.Map<String, Object> request) {
        String phoneNumber = request.get("phoneNumber").toString();
        java.math.BigDecimal amount = new java.math.BigDecimal(request.get("amount").toString());

        log.info("🏧 Retrait de {} sur le wallet {}", amount, phoneNumber);
        WalletResponse response = walletService.withdraw(phoneNumber, amount);
        return ResponseEntity.ok(response);
    }

    // ===== FEATURE 8 : TRANSFER =====
    @PostMapping("/transfer")
    @Operation(summary = "Effectuer un transfert entre deux portefeuilles")
    public ResponseEntity<Void> transfer(@RequestBody java.util.Map<String, Object> request) {
        String senderPhone = request.get("senderPhone").toString();
        String receiverPhone = request.get("receiverPhone").toString();
        java.math.BigDecimal amount = new java.math.BigDecimal(request.get("amount").toString());

        log.info("🔄 Transfert de {} de {} vers {}", amount, senderPhone, receiverPhone);
        walletService.transfer(senderPhone, receiverPhone, amount);
        return ResponseEntity.ok().build();
    }

    // ===== FEATURE 11 : TRANSACTIONS HISTORY =====
    @GetMapping("/{phoneNumber}/transactions")
    @Operation(summary = "Consulter l'historique des transactions")
    public ResponseEntity<org.springframework.data.domain.Page<com.badwallet.api.model.entity.Transaction>> getTransactions(
            @PathVariable String phoneNumber,
            @org.springframework.data.web.PageableDefault(size = 20) org.springframework.data.domain.Pageable pageable) {

        log.info("📊 Consultation de l'historique des transactions pour: {}", phoneNumber);
        return ResponseEntity.ok(walletService.getTransactions(phoneNumber, pageable));
    }
}