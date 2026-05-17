package com.progressoft.service.charge;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PercentageFeeImpl implements TransferCharges {

    private final BigDecimal percentage;

    public PercentageFeeImpl(BigDecimal percentage) {
        this.percentage = percentage;
    }

    @Override
    public BigDecimal calculateFee(BigDecimal transactionAmount) {
        return this.percentage.multiply(transactionAmount).multiply(new BigDecimal("0.01"))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
