package com.badwallet.api.controller;

import com.badwallet.api.model.entity.Facture;
import com.badwallet.api.repository.FactureRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/external")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Proxy API", description = "Endpoints proxy pour consulter les factures externes")
public class ExternalController {

    private final FactureRepository factureRepository;

    @GetMapping("/factures/{walletCode}/current")
    @Operation(summary = "Consulter les factures impayées du mois en cours",
            description = "Retourne toutes les factures impayées du mois en cours pour un wallet donné")
    public ResponseEntity<List<Facture>> getCurrentMonthFactures(
            @PathVariable String walletCode,
            @RequestParam(required = false)
            @Parameter(description = "Filtrer par unité de paiement (ISM, WOYAFAL, etc.)")
            String unite) {

        log.info("Consultation des factures du mois en cours pour wallet: {}, filtre: {}", walletCode, unite);

        List<Facture> factures;
        String currentPeriod = YearMonth.now().toString(); // "2026-06"

        if (unite != null && !unite.isEmpty()) {
            factures = factureRepository.findByWalletCodeAndPaidFalseAndServiceName(walletCode, unite);
        } else {
            factures = factureRepository.findByWalletCodeAndPaidFalse(walletCode);
        }

        // Filtrer uniquement les factures du mois en cours
        factures = factures.stream()
                .filter(f -> currentPeriod.equals(f.getPeriod()))
                .toList();

        log.info("{} factures trouvées pour le wallet {}", factures.size(), walletCode);
        return ResponseEntity.ok(factures);
    }

    @GetMapping("/factures/{walletCode}/periode")
    @Operation(summary = "Consulter les factures impayées sur une période",
            description = "Retourne les factures impayées entre deux dates")
    public ResponseEntity<List<Facture>> getFacturesByPeriod(
            @PathVariable String walletCode,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate debut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin) {

        log.info("Consultation des factures pour wallet: {}, période: {} à {}", walletCode, debut, fin);

        List<Facture> factures = factureRepository.findUnpaidBetweenDates(walletCode, debut, fin);

        log.info("{} factures trouvées pour la période", factures.size());
        return ResponseEntity.ok(factures);
    }

    @GetMapping("/factures/{walletCode}")
    @Operation(summary = "Consulter toutes les factures d'un wallet")
    public ResponseEntity<List<Facture>> getAllFactures(@PathVariable String walletCode) {
        log.info("Consultation de toutes les factures pour wallet: {}", walletCode);

        List<Facture> factures = factureRepository.findByWalletCodeAndPaidFalse(walletCode);
        return ResponseEntity.ok(factures);
    }
}