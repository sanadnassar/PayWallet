package com.progressoft.repository.jdbc;

import com.progressoft.domain.User;
import com.progressoft.domain.Wallet;
import com.progressoft.repository.UserRepository;
import com.progressoft.repository.WalletRepository;
import com.progressoft.repository.jdbc.utils.DatabaseConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JdbcWalletRepositoryIT {

    private WalletRepository walletRepository;
    private UserRepository userRepository;
    private User testUser;

    private Connection connection;

    @BeforeEach
    void setUp() throws Exception {

        this.connection = DatabaseConfig.getConnection();

        walletRepository = new JdbcWalletRepository(connection);
        userRepository = new JdbcUserRepository(connection);

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE transactions, wallets, users RESTART IDENTITY CASCADE");
        }

        testUser = new User("tester", "test@progressoft.com", "pass");
        userRepository.saveUser(testUser);
    }

    @Test
    @DisplayName("Test 1: Save wallet and check auto-generated ID")
    void saveWalletTest() {
        Wallet wallet = new Wallet(testUser.getId(), new BigDecimal("100.00"), "JOD");

        walletRepository.saveWallet(wallet);

        assertNotNull(wallet.getId());
        assertTrue(wallet.getId() > 0);
    }

    @Test
    @DisplayName("Test 2: Retrieve wallet by user ID")
    void findWalletbyUserIdTest() {
        Wallet wallet = new Wallet(testUser.getId(), new BigDecimal("250.00"), "JOD");
        walletRepository.saveWallet(wallet);

        Optional<Wallet> found = walletRepository.findWalletbyUserId(wallet);

        assertTrue(found.isPresent());
        assertEquals(testUser.getId(), found.get().getUserId());
        assertEquals(0, new BigDecimal("250.00").compareTo(found.get().getBalance()));
    }

    @Test
    @DisplayName("Test 3: Update wallet balance")
    void updateBalanceTest() {
        Wallet wallet = new Wallet(testUser.getId(), new BigDecimal("50.00"), "JOD");
        walletRepository.saveWallet(wallet);

        BigDecimal balance = new BigDecimal("50.00");
        walletRepository.updateBalance(wallet, balance);

        Optional<Wallet> updated = walletRepository.findWalletbyUserId(wallet);

        assertTrue(updated.isPresent());
        assertEquals(0, new BigDecimal("100.00").compareTo(updated.get().getBalance()));
        assertEquals(0, new BigDecimal("100.00").compareTo(wallet.getBalance()));
    }
}