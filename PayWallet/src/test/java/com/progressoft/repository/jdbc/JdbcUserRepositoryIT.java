package com.progressoft.repository.jdbc;

import com.progressoft.domain.User;
import com.progressoft.repository.UserRepository;
import com.progressoft.repository.jdbc.utils.DatabaseConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;



class JdbcUserRepositoryIT {

    private UserRepository userRepository;
    private Connection connection;

    @BeforeEach
    void setUp() throws Exception {

        this.connection = DatabaseConfig.getConnection();

        userRepository = new JdbcUserRepository(connection);

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE users RESTART IDENTITY CASCADE");
        }
    }

    @Test
    @DisplayName("Test 1: Save user and check auto-generated ID")
    void saveUserTest() {
        User user = new User("tester", "test@progressoft.com", "pass");

        userRepository.saveUser(user);

        assertNotNull(user.getId(), "ID should not be null after save");
        assertTrue(user.getId() > 0, "ID should be a positive number");
    }

    @Test
    @DisplayName("Test 2: Retrieve user by ID")
    void findUserByIdTest() {
        User user = new User("tester", "test@progressoft.com", "pass");
        userRepository.saveUser(user);

        Optional<User> foundUser = userRepository.findUserById(user);

        assertTrue(foundUser.isPresent());
        foundUser.ifPresent(u -> {
            assertEquals("tester", u.getUsername());
            assertEquals("test@progressoft.com", u.getEmail());
        });
    }

    @Test
    @DisplayName("Test 3: Retrieve user by Username")
    void findUserByUsernameTest() {
        User user = new User("tester", "test@progressoft.com", "pass");
        userRepository.saveUser(user);

        Optional<User> foundUser = userRepository.findUserByUsername(user);

        assertTrue(foundUser.isPresent(), "User should be found by username");
        assertEquals("tester", foundUser.get().getUsername());
        assertEquals(user.getId(), foundUser.get().getId());
    }
}