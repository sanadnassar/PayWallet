package com.progressoft.repository.jdbc;

import com.progressoft.domain.TransactionStatus;
import com.progressoft.domain.TransactionType;
import com.progressoft.domain.Wallet;
import com.progressoft.repository.TransactionRepository; // to implement the interface
import com.progressoft.repository.jdbc.utils.DatabaseConfig; // to establish connection
import com.progressoft.domain.Transaction; // to use transaction methods
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransactionRepository implements TransactionRepository{

    private final Connection connection;

    public JdbcTransactionRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void saveTransaction(Transaction transaction) {
        String SQLStatement = "INSERT INTO transactions (from_wallet_id, to_wallet_id, amount, type, status, created_at)" +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(SQLStatement, Statement.RETURN_GENERATED_KEYS)) {

            if (transaction.getFromWalletId() != null) {
                pstmt.setLong(1, transaction.getFromWalletId());
            } else {
                pstmt.setNull(1, Types.BIGINT);
            }

            if (transaction.getToWalletId() != null) {
                pstmt.setLong(2, transaction.getToWalletId());
            } else {
                pstmt.setNull(2, Types.BIGINT);
            }

            pstmt.setBigDecimal(3, transaction.getAmount());
            pstmt.setString(4, transaction.getType().name());
            pstmt.setString(5, transaction.getStatus().name());
            pstmt.setTimestamp(6, Timestamp.valueOf(transaction.getCreatedAt()));

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) transaction.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction in database.");
        }
    }

    @Override
    public List<Transaction> userTransactions(Wallet wallet) {
        List<Transaction> transactions = new ArrayList<>();

        String SQLStatement = "SELECT * FROM transactions WHERE from_wallet_id = ? OR to_wallet_id = ? " +
                "ORDER BY created_at DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(SQLStatement)) {

            pstmt.setLong(1, wallet.getId());
            pstmt.setLong(2, wallet.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = Transaction.builder()
                            .id(rs.getLong("id"))
                            .fromWalletId(rs.getObject("from_wallet_id", Long.class))
                            .toWalletId(rs.getObject("to_wallet_id", Long.class))
                            .amount(rs.getBigDecimal("amount"))
                            .type(TransactionType.valueOf(rs.getString("type")))
                            .status(TransactionStatus.valueOf(rs.getString("status")))
                            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                            .build();

                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching transactions for wallet: " + wallet.getId(), e);
        }

        return transactions;
    }
}