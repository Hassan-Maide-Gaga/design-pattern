package com.badwallet.api.service.strategy;

import com.badwallet.api.model.dto.PaymentRequest;
import com.badwallet.api.model.dto.PaymentResponse;

public interface PaymentStrategy {
    PaymentResponse processPayment(PaymentRequest request);
    String getServiceName();
    boolean supports(String serviceName);
}