package com.progressoft.service.charge;

import com.progressoft.service.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FixedFeeImpl implements TransferCharges {

    private final BigDecimal fixedFeeAmount;

    public FixedFeeImpl(BigDecimal fixedFeeAmount) {
        this.fixedFeeAmount = fixedFeeAmount;
    }

    @Override
    public BigDecimal calculateDeduction(BigDecimal transactionAmount) {
        return transactionAmount.add(fixedFeeAmount);
    }
}
