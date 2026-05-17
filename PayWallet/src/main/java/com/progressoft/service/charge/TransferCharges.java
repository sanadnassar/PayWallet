package com.progressoft.service.charge;

import java.math.BigDecimal;

public interface TransferCharges {
    BigDecimal calculateFee(BigDecimal transactionAmount);
}
