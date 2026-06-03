package com.progressoft.service.charge;

import java.math.BigDecimal;

public class NoChargeImpl implements TransferCharges {

    @Override
    public BigDecimal calculateDeduction(BigDecimal transactionAmount) {
        return transactionAmount;
    }
}