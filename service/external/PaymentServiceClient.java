package com.badwallet.api.service.external;

import com.badwallet.api.model.dto.PaymentRequest;
import com.badwallet.api.model.dto.PaymentResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceClient {

    private final WebClient webClient;

    @Value("${external.payment-service.url:http://localhost:8081}")
    private String paymentServiceUrl;

    @Value("${external.payment-service.timeout:5000}")
    private long timeout;

    @CircuitBreaker(name = "paymentService", fallbackMethod = "fallbackPayment")
    @Retry(name = "paymentService", fallbackMethod = "fallbackPayment")
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Appel du payment-service pour le paiement de {} au service {}",
                request.getAmount(), request.getServiceName());

        try {
            return webClient.post()
                    .uri(paymentServiceUrl + "/api/payments/process")
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .flatMap(error -> Mono.error(new RuntimeException("Erreur payment-service: " + error))))
                    .bodyToMono(PaymentResponse.class)
                    .timeout(Duration.ofMillis(timeout))
                    .block();
        } catch (WebClientResponseException e) {
            log.error("Erreur HTTP lors de l'appel au payment-service: {}", e.getStatusCode());
            throw new RuntimeException("Erreur appel payment-service: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Erreur lors de l'appel au payment-service", e);
            throw new RuntimeException("Erreur technique: " + e.getMessage(), e);
        }
    }

    // Fallback en cas d'échec du Circuit Breaker ou du Retry
    public PaymentResponse fallbackPayment(PaymentRequest request, Throwable throwable) {
        log.error("Fallback déclenché pour le paiement: {}", request, throwable);

        return PaymentResponse.builder()
                .success(false)
                .message("Service de paiement temporairement indisponible. Veuillez réessayer plus tard.")
                .reference("FALLBACK-" + System.currentTimeMillis())
                .timestamp(java.time.LocalDateTime.now())
                .amount(request.getAmount())
                .serviceName(request.getServiceName())
                .build();
    }

    // Fallback spécifique pour les erreurs de timeout
    public PaymentResponse fallbackPaymentTimeout(PaymentRequest request, Throwable throwable) {
        log.error("Timeout lors de l'appel au payment-service", throwable);

        return PaymentResponse.builder()
                .success(false)
                .message("Le service de paiement est lent. Réessayez dans quelques instants.")
                .reference("TIMEOUT-" + System.currentTimeMillis())
                .timestamp(java.time.LocalDateTime.now())
                .amount(request.getAmount())
                .serviceName(request.getServiceName())
                .build();
    }
}