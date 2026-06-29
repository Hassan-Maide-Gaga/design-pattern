package com.badwallet.api.service.strategy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PercentageWithMaxFeeStrategy implements WithdrawalFeeStrategy {

    @Value("${wallet.withdrawal-fee-percent:0.01}")
    private double feePercent;

    @Value("${wallet.withdrawal-fee-max:5000}")
    private double maxFee;

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        BigDecimal calculatedFee = amount.multiply(BigDecimal.valueOf(feePercent))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal maxFeeAmount = BigDecimal.valueOf(maxFee);

        return calculatedFee.min(maxFeeAmount);
    }
}