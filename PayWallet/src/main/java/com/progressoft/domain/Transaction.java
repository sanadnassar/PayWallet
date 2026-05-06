package com.progressoft.domain;
import java.time.LocalDateTime;

public class Transaction {
    private final int id;
    private final int fromWalletId;
    private final int toWalletId;
    private final double amount;
    private final TransactionType type;
    private TransactionStatus status;
    private final LocalDateTime createdAt;

    public Transaction(int id, int fromWalletId, int toWalletId, double amount, TransactionType type, TransactionStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.fromWalletId = fromWalletId;
        this.toWalletId = toWalletId;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return this.id;
    }

    public int getFromWalletId() {
        return this.fromWalletId;
    }

    public int getToWalletId() {
        return this.toWalletId;
    }

    public double getAmount() {
        return this.amount;
    }

    public TransactionType getType() {
        return this.type;
    }

    public TransactionStatus getStatus() {
        return this.status;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
}
