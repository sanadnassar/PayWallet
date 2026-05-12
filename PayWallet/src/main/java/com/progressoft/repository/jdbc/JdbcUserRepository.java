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
        String SQLStatement = "INSERT INTO users (username, email, password_hash, created_at) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(SQLStatement, Statement.RETURN_GENERATED_KEYS);) {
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
            throw new RuntimeException("Failed to save user to database.");
        }
    }

    @Override
    public Optional<User> findUserById(User user) {
        String SQLStatement = "SELECT * FROM users " +
                "WHERE id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(SQLStatement);) {

            preparedStatement.setLong(1, user.getId());

            try (ResultSet rs = preparedStatement.executeQuery()) {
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
        try (PreparedStatement preparedStatement = connection.prepareStatement(SQLStatement);) {
            preparedStatement.setString(1, user.getUsername());
            try (ResultSet rs = preparedStatement.executeQuery()) {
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
