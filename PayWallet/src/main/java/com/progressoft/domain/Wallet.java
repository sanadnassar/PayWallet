package com.progressoft.domain;

import java.math.BigDecimal;

public class Wallet {
    private int id;
    private int userId;
    private BigDecimal balance;
    private String currency;

    public Wallet(int ID, int UserID, BigDecimal Balance, String Currency) {
        this.id = ID;
        this.userId = UserID;
        this.balance = Balance;
        this.currency = Currency;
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
