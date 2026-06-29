package com.badwallet.api.service.strategy;

import com.badwallet.api.model.dto.PaymentRequest;
import com.badwallet.api.model.dto.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@Slf4j
public class WoyafalPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Traitement du paiement WOYAFAL pour {} CFA - Téléphone: {}",
                request.getAmount(), request.getPhoneNumber());

        // Simulation de l'appel à l'API WOYAFAL
        try {
            // Simuler un délai de traitement
            Thread.sleep(800);

            // Simuler un succès aléatoire (90% de réussite)
            if (Math.random() < 0.90) {
                return PaymentResponse.builder()
                        .success(true)
                        .message("Paiement WOYAFAL effectué avec succès")
                        .reference("WOYA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                        .transactionId("TRX-WOYA-" + System.currentTimeMillis())
                        .timestamp(LocalDateTime.now())
                        .amount(request.getAmount())
                        .serviceName("WOYAFAL")
                        .build();
            } else {
                return PaymentResponse.builder()
                        .success(false)
                        .message("Erreur lors du traitement du paiement WOYAFAL")
                        .reference("WOYA-ERR-" + System.currentTimeMillis())
                        .timestamp(LocalDateTime.now())
                        .amount(request.getAmount())
                        .serviceName("WOYAFAL")
                        .build();
            }
        } catch (InterruptedException e) {
            log.error("Erreur lors du paiement WOYAFAL", e);
            Thread.currentThread().interrupt();
            return PaymentResponse.builder()
                    .success(false)
                    .message("Erreur technique lors du paiement WOYAFAL")
                    .timestamp(LocalDateTime.now())
                    .amount(request.getAmount())
                    .serviceName("WOYAFAL")
                    .build();
        }
    }

    @Override
    public String getServiceName() {
        return "WOYAFAL";
    }

    @Override
    public boolean supports(String serviceName) {
        return "WOYAFAL".equalsIgnoreCase(serviceName);
    }
}