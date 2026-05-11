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

    @Override
    public Wallet saveWallet(Wallet wallet) {
        String SQLStatement = "INSERT INTO wallets (user_id, balance, currency, created_at) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection()) {
            PreparedStatement pstmt = connection.prepareStatement(SQLStatement, Statement.RETURN_GENERATED_KEYS);
            LocalDateTime time = LocalDateTime.now();
            pstmt.setLong(1, wallet.getUserId());
            pstmt.setBigDecimal(2, wallet.getBalance());
            pstmt.setString(3, wallet.getCurrency());
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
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
    public Optional<Wallet> findWalletbyUserId(Wallet wallet) {
        String SQLStatement = "SELECT * FROM wallets " +
                "WHERE user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(SQLStatement);) {

            pstmt.setLong(1, wallet.getUserId());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Wallet foundWallet = new Wallet(rs.getLong("user_id"), rs.getBigDecimal("balance"), rs.getString("currency"));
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
    public void updateBalance(Wallet wallet, BigDecimal balance) {
        String SQLStatement = "UPDATE wallets SET balance = balance + ? WHERE id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(SQLStatement)) {

            pstmt.setBigDecimal(1, balance);
            pstmt.setLong(2, wallet.getId());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                wallet.setBalance(wallet.getBalance().add(balance));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error in updateBalance() for Wallet ID: " + wallet.getId(), e);
        }
    }
}
