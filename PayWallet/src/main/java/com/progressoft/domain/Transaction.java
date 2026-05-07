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

    private Transaction(TransactionBuilder transactionBuilder) {
        this.id = transactionBuilder.id;
        this.fromWalletId = transactionBuilder.fromWalletId;
        this.toWalletId = transactionBuilder.toWalletId;
        this.amount = transactionBuilder.amount;
        this.type = transactionBuilder.type;
        this.status = transactionBuilder.status;
        this.createdAt = transactionBuilder.createdAt;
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

    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public static class TransactionBuilder {
        private int id;
        private int fromWalletId;
        private int toWalletId;
        private BigDecimal amount;
        private TransactionType type;
        private TransactionStatus status;
        private LocalDateTime createdAt;

        public TransactionBuilder id(int id) {
            this.id = id;
            return this;
        }
        public TransactionBuilder fromWalletId(int fromWalletId) {
            this.fromWalletId = fromWalletId;
            return this;
        }
        public TransactionBuilder toWalletId(int toWalletId) {
            this.toWalletId = toWalletId;
            return this;
        }
        public TransactionBuilder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public TransactionBuilder type(TransactionType type) {
            this.type = type;
            return this;
        }

        public TransactionBuilder status(TransactionStatus status) {
            this.status = status;
            return this;
        }

        public TransactionBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Transaction build() {
            return new Transaction(this);
        }
    }
}
