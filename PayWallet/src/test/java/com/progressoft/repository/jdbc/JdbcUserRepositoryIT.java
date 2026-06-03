package com.progressoft.repository.jdbc;

import com.progressoft.domain.User;
import com.progressoft.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class JdbcUserRepositoryIT extends JdbcRepositoryMockDb {

    private UserRepository userRepository;
    private String username = "tester";

    @BeforeEach
    void setUp() {
        userRepository = new JdbcUserRepository(connection);
    }

    @Test
    @DisplayName("Test 1: Save user and check auto-generated ID")
    void givenValidUser_whenSaved_thenIdIsGenerated() {
        User user = new User(username, "test@progressoft.com", "pass");

        userRepository.saveUser(user);

        assertNotNull(user.getId(), "ID should not be null after save");
        assertTrue(user.getId() > 0, "ID should be a positive number");
    }

    @Test
    @DisplayName("Test 2: Retrieve user by ID")
    void givenExistingUser_whenFetchedById_thenReturnsMatchingUser() {
        User user = new User(username, "test@progressoft.com", "pass");
        userRepository.saveUser(user);

        Long generatedId = user.getId();

        Optional<User> foundUser = userRepository.findUserById(generatedId);

        assertTrue(foundUser.isPresent());
        foundUser.ifPresent(u -> {
            assertEquals(username, u.getUsername());
            assertEquals("test@progressoft.com", u.getEmail());
        });
    }

    @Test
    @DisplayName("Test 3: Retrieve user by Username")
    void givenExistingUser_whenFetchedByUsername_thenReturnsMatchingUser() {
        User user = new User(username, "test@progressoft.com", "pass");
        userRepository.saveUser(user);

        Optional<User> foundUser = userRepository.findUserByUsername(username);

        assertTrue(foundUser.isPresent(), "User should be found by username");
        assertEquals(username, foundUser.get().getUsername());
        assertEquals(user.getId(), foundUser.get().getId());
    }
}