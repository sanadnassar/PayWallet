package com.progressoft.repository.jdbc;

import com.progressoft.repository.UserRepository; // to implement the interface
import com.progressoft.repository.jdbc.utils.DatabaseConfig; // to establish connection
import com.progressoft.domain.User; // to use User methods
import java.sql.*;
import java.util.Optional;
import java.time.LocalDateTime;

public class JdbcUserRepository implements UserRepository {
    @Override
    public User saveUser(User user) {
        String SQLStatement = "INSERT INTO users (username, email, password_hash, created_at) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConfig.getConnection()) {
            PreparedStatement pstmt = connection.prepareStatement(SQLStatement, Statement.RETURN_GENERATED_KEYS);
            LocalDateTime time = LocalDateTime.now();
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPasswordHash());
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user to database.");
        }
    }

    @Override
    public Optional<User> findUserById(User user) {
        String SQLStatement = "SELECT * FROM users " +
                "WHERE id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(SQLStatement);) {

            pstmt.setLong(1, user.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User foundUser = new User(rs.getString("username"), rs.getString("email"), rs.getString("password_hash"));
                    foundUser.setId(rs.getLong("id"));
                    return Optional.of(foundUser);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error in findUserById(): " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findUserByUsername(User user) {
        String SQLStatement = "SELECT * FROM users " +
                "WHERE username = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(SQLStatement);) {
            pstmt.setString(1, user.getUsername());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User foundUser = new User(rs.getString("username"), rs.getString("email"), rs.getString("password_hash"));
                    foundUser.setId(rs.getLong("id"));
                    return Optional.of(foundUser);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error in findUserByUsername(): " + e.getMessage());
        }
        return Optional.empty();
    }
}
