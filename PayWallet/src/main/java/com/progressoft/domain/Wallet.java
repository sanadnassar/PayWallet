package com.progressoft.domain;

public class Wallet {
    private int id;
    private int userId;
    private double balance;
    private String currency;

    public Wallet(int ID, int UserID, double Balance, String Currency) {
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

    public double getBalance() {
        return this.balance;
    }

    public String getCurrency() {
        return this.currency;
    }
}
