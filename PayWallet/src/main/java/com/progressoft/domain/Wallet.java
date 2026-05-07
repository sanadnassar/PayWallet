package com.progressoft.domain;

import java.math.BigDecimal;

public class Wallet {
    private final int id;
    private final int userId;
    private final BigDecimal balance;
    private final String currency;

    public Wallet(int id, int userId, BigDecimal balance, String currency) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
        this.currency = currency;
    }

    public int getId() {
        return this.id;
    }

    public int getUserId() {
        return this.userId;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    public String getCurrency() {
        return this.currency;
    }
}
