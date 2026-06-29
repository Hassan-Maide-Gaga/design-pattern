package com.badwallet.api.service.context;

import com.badwallet.api.model.dto.PaymentRequest;
import com.badwallet.api.model.dto.PaymentResponse;
import com.badwallet.api.service.strategy.PaymentStrategy;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentContext {

    private final List<PaymentStrategy> strategyList;
    private final Map<String, PaymentStrategy> strategyMap = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        for (PaymentStrategy strategy : strategyList) {
            String serviceName = strategy.getServiceName().toLowerCase();
            strategyMap.put(serviceName, strategy);
            log.info("Stratégie enregistrée pour le service: {}", serviceName);
        }
    }

    public PaymentResponse executePayment(PaymentRequest request) {
        String serviceName = request.getServiceName().toLowerCase();
        PaymentStrategy strategy = strategyMap.get(serviceName);

        if (strategy == null) {
            log.error("Aucune stratégie trouvée pour le service: {}", serviceName);
            return PaymentResponse.builder()
                    .success(false)
                    .message("Service non supporté: " + serviceName)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();
        }

        log.info("Exécution du paiement via la stratégie: {}", strategy.getClass().getSimpleName());
        return strategy.processPayment(request);
    }

    public boolean supportsService(String serviceName) {
        return strategyMap.containsKey(serviceName.toLowerCase());
    }
}