package com.badwallet.api.service.strategy;

import com.badwallet.api.model.dto.PaymentRequest;
import com.badwallet.api.model.dto.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@Slf4j
public class ISMPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Traitement du paiement ISM pour {} CFA - Téléphone: {}",
                request.getAmount(), request.getPhoneNumber());

        // Simulation de l'appel à l'API ISM
        try {
            // Simuler un délai de traitement
            Thread.sleep(1000);

            // Simuler un succès aléatoire (95% de réussite)
            if (Math.random() < 0.95) {
                return PaymentResponse.builder()
                        .success(true)
                        .message("Paiement ISM effectué avec succès")
                        .reference("ISM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                        .transactionId("TRX-ISM-" + System.currentTimeMillis())
                        .timestamp(LocalDateTime.now())
                        .amount(request.getAmount())
                        .serviceName("ISM")
                        .build();
            } else {
                return PaymentResponse.builder()
                        .success(false)
                        .message("Erreur lors du traitement du paiement ISM")
                        .reference("ISM-ERR-" + System.currentTimeMillis())
                        .timestamp(LocalDateTime.now())
                        .amount(request.getAmount())
                        .serviceName("ISM")
                        .build();
            }
        } catch (InterruptedException e) {
            log.error("Erreur lors du paiement ISM", e);
            Thread.currentThread().interrupt();
            return PaymentResponse.builder()
                    .success(false)
                    .message("Erreur technique lors du paiement ISM")
                    .timestamp(LocalDateTime.now())
                    .amount(request.getAmount())
                    .serviceName("ISM")
                    .build();
        }
    }

    @Override
    public String getServiceName() {
        return "ISM";
    }

    @Override
    public boolean supports(String serviceName) {
        return "ISM".equalsIgnoreCase(serviceName);
    }
}