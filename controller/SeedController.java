package com.badwallet.api.controller;

import com.badwallet.api.service.SeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Seeding", description = "Endpoints pour le seeding de la base de données")
public class SeedController {

    private final SeedService seedService;

    @PostMapping("/seed")
    @Operation(
            summary = "Seeder la base de données (Async)",
            description = "Génère des wallets et des transactions de test de manière asynchrone"
    )
    public ResponseEntity<Map<String, Object>> seedDatabase(
            @Parameter(description = "Nombre de wallets à créer", example = "10")
            @RequestParam(defaultValue = "10") int numWallets,

            @Parameter(description = "Nombre de transactions par wallet", example = "100")
            @RequestParam(defaultValue = "100") int eventsPerWallet) {

        log.info("📥 Requête de seeding reçue: {} wallets, {} événements chacun", numWallets, eventsPerWallet);

        CompletableFuture<String> seedFuture = seedService.seedDatabase(numWallets, eventsPerWallet);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "STARTED");
        response.put("message", "Seeding démarré avec " + numWallets + " wallets et " + eventsPerWallet + " transactions par wallet");
        response.put("numWallets", numWallets);
        response.put("eventsPerWallet", eventsPerWallet);
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }
}