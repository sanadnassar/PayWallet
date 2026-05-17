package com.progressoft.service.charge;

import java.math.BigDecimal;

public class FixedFeeImpl implements TransferCharges {

    private final BigDecimal fixedFeeAmount;

    public FixedFeeImpl(BigDecimal fixedFeeAmount) {
        this.fixedFeeAmount = fixedFeeAmount;
    }

    @Override
    public BigDecimal calculateFee(BigDecimal transactionAmount) {
        return fixedFeeAmount;
    }
}
