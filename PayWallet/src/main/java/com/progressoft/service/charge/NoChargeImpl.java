package com.progressoft.service.charge;

import java.math.BigDecimal;

public class NoChargeImpl implements TransferCharges {

    @Override
    public BigDecimal calculateFee(BigDecimal transactionAmount) {
        return BigDecimal.ZERO;
    }
}