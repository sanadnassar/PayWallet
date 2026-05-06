package com.progressoft.domain;

public final class Money {
    private final double amount;
    private final String currency;

    public Money(double Amount, String Currency) {
        this.amount = Amount;
        this.currency = Currency;
    }

    public double getAmount() {
        return this.amount;
    }

    public String getCurrency() {
        return this.currency;
    }
}
