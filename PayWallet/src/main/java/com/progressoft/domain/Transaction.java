package com.progressoft.domain;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private final int id;
    private final int fromWalletId;
    private final int toWalletId;
    private final BigDecimal amount;
    private final TransactionType type;
    private TransactionStatus status;
    private final LocalDateTime createdAt;

    private Transaction(Builder builder) {
        this.id = builder.id;
        this.fromWalletId = builder.fromWalletId;
        this.toWalletId = builder.toWalletId;
        this.amount = builder.amount;
        this.type = builder.type;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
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

    public BigDecimal getAmount() {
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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int id;
        private int fromWalletId;
        private int toWalletId;
        private BigDecimal amount;
        private TransactionType type;
        private TransactionStatus status;
        private LocalDateTime createdAt;

        public Builder id(int id) {
            this.id = id;
            return this;
        }
        public Builder fromWalletId(int fromWalletId) {
            this.fromWalletId = fromWalletId;
            return this;
        }
        public Builder toWalletId(int toWalletId) {
            this.toWalletId = toWalletId;
            return this;
        }
        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder type(TransactionType type) {
            this.type = type;
            return this;
        }

        public Builder status(TransactionStatus status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Transaction build() {
            return new Transaction(this);
        }
    }
}
