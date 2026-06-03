package com.progressoft.repository.jdbc;

import com.progressoft.repository.UserRepository; // to implement the interface
import com.progressoft.repository.jdbc.utils.DatabaseConfig; // to establish connection
import com.progressoft.domain.User; // to use User methods
import java.sql.*;
import java.util.Optional;
import java.time.LocalDateTime;

public class JdbcUserRepository implements UserRepository {

    private final Connection connection;

    public JdbcUserRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public User saveUser(User user) {
        String sqlStatement = "INSERT INTO users (username, email, password_hash, created_at) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement, Statement.RETURN_GENERATED_KEYS);) {
            LocalDateTime time = LocalDateTime.now();
            preparedStatement.setString(1, user.getUsername());
            preparedStatement.setString(2, user.getEmail());
            preparedStatement.setString(3, user.getPasswordHash());
            preparedStatement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            preparedStatement.executeUpdate();

            try (ResultSet rs = preparedStatement.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user to database: " + e.getMessage());
        }
    }

    @Override
    public Optional<User> findUserById(Long userId) {
        String sqlStatement = "SELECT * FROM users " +
                "WHERE id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement);) {

            preparedStatement.setLong(1, userId);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                User foundUser = new User(rs.getString("username"), rs.getString("email"), rs.getString("password_hash"));
                foundUser.setId(userId);
                return Optional.of(foundUser);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error in findUserById(): " + e.getMessage());
        }
    }

    @Override
    public Optional<User> findUserByUsername(String username) {
        String sqlStatement = "SELECT * FROM users " +
                "WHERE username = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlStatement);) {
            preparedStatement.setString(1, username);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    User foundUser = new User(username, rs.getString("email"), rs.getString("password_hash"));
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
