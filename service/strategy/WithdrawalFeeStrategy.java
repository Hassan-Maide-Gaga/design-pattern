package com.badwallet.api.service.strategy;

import java.math.BigDecimal;

public interface WithdrawalFeeStrategy {
    BigDecimal calculateFee(BigDecimal amount);
}