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
        String sqlStatement = "INSERT INTO transactions (from_wallet_id, to_wallet_id, amount, type, status, created_at)" +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement, Statement.RETURN_GENERATED_KEYS)) {

            if (transaction.getFromWalletId() != null) {
                preparedStatement.setLong(1, transaction.getFromWalletId());
            } else {
                preparedStatement.setNull(1, Types.BIGINT);
            }

            if (transaction.getToWalletId() != null) {
                preparedStatement.setLong(2, transaction.getToWalletId());
            } else {
                preparedStatement.setNull(2, Types.BIGINT);
            }

            preparedStatement.setBigDecimal(3, transaction.getAmount());
            preparedStatement.setString(4, transaction.getType().name());
            preparedStatement.setString(5, transaction.getStatus().name());
            preparedStatement.setTimestamp(6, Timestamp.valueOf(transaction.getCreatedAt()));

            preparedStatement.executeUpdate();

            try (ResultSet rs = preparedStatement.getGeneratedKeys()) {
                if (rs.next()) transaction.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction in database.");
        }
    }

    @Override
    public List<Transaction> walletTransactions(Wallet wallet) {
        List<Transaction> transactions = new ArrayList<>();

        String sqlStatement = "SELECT * FROM transactions WHERE from_wallet_id = ? OR to_wallet_id = ? " +
                "ORDER BY created_at DESC";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement)) {

            preparedStatement.setLong(1, wallet.getId());
            preparedStatement.setLong(2, wallet.getId());

            try (ResultSet rs = preparedStatement.executeQuery()) {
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