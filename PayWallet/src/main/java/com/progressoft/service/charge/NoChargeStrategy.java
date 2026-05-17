package com.progressoft.service.charge;

import java.math.BigDecimal;

public class NoChargeStrategy implements TransferCharges {

    @Override
    public BigDecimal calculateFee(BigDecimal transactionAmount) {
        return BigDecimal.ZERO;
    }
}