package com.progressoft.service.charge;

import java.math.BigDecimal;

public class FixedFeeStrategy implements TransferCharges {

    private final BigDecimal fixedFeeAmount;

    public FixedFeeStrategy(BigDecimal fixedFeeAmount) {
        this.fixedFeeAmount = fixedFeeAmount;
    }

    @Override
    public BigDecimal calculateFee(BigDecimal transactionAmount) {
        return fixedFeeAmount;
    }
}
