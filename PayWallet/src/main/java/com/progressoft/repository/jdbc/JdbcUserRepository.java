package com.progressoft.repository.jdbc;

import com.progressoft.repository.UserRepository; // to implement the interface
import com.progressoft.repository.jdbc.utils.DatabaseConfig; // to establish connection
import com.progressoft.domain.User; // to use User methods
import java.sql.*;
import java.util.Optional;
import java.time.LocalDateTime;

public class JdbcUserRepository implements UserRepository {
    @Override
    public void saveUser(User user) {
        String SQLStatement = "INSERT INTO users (username, email, password_hash, created_at) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConfig.getConnection()) {
            PreparedStatement pstmt = connection.prepareStatement(SQLStatement, Statement.RETURN_GENERATED_KEYS);
            LocalDateTime time = LocalDateTime.now();
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getUsername());
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save to database.");
        }
    }

    @Override
    public Optional<User> findUserById(long id) {
        return Optional.empty();
    }

    @Override
    public Optional<User> findUserByUsername(String username) {
        return Optional.empty();
    }
}
