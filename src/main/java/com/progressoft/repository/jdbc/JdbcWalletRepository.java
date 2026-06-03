package com.progressoft.repository.jdbc;

import com.progressoft.domain.User;
import com.progressoft.repository.WalletRepository;
import com.progressoft.repository.jdbc.utils.DatabaseConfig;
import com.progressoft.domain.Wallet;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;
import java.time.LocalDateTime;

public class JdbcWalletRepository implements WalletRepository{

    private final Connection connection;

    public JdbcWalletRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Wallet saveWallet(Wallet wallet) {
        String sqlStatement = "INSERT INTO wallets (user_id, balance, currency, created_at) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement, Statement.RETURN_GENERATED_KEYS);) {
            LocalDateTime time = LocalDateTime.now();
            preparedStatement.setLong(1, wallet.getUserId());
            preparedStatement.setBigDecimal(2, wallet.getBalance());
            preparedStatement.setString(3, wallet.getCurrency());
            preparedStatement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            preparedStatement.executeUpdate();

            try (ResultSet rs = preparedStatement.getGeneratedKeys()) {
                if (rs.next()) {
                    wallet.setId(rs.getLong(1));
                }
            }
            return wallet;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save wallet to database.");
        }
    }

    @Override
    public Optional<Wallet> findWalletbyUserId(Long userId) {
        String sqlStatement = "SELECT * FROM wallets " +
                "WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement);) {

            preparedStatement.setLong(1, userId);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    Wallet foundWallet = new Wallet(userId, rs.getBigDecimal("balance"), rs.getString("currency"));
                    foundWallet.setId(rs.getLong("id"));
                    return Optional.of(foundWallet);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error in findUserById(): " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void updateBalance(Wallet wallet, BigDecimal newBalance) {
        String sqlStatement = "UPDATE wallets SET balance = ? WHERE id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement)) {

            preparedStatement.setBigDecimal(1, newBalance);
            preparedStatement.setLong(2, wallet.getId());

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                wallet.setBalance(newBalance);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error in updateBalance() for Wallet ID: " + wallet.getId(), e);
        }
    }
}
