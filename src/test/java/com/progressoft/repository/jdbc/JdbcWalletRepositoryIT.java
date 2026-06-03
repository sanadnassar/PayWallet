package com.progressoft.repository.jdbc;

import com.progressoft.domain.User;
import com.progressoft.domain.Wallet;
import com.progressoft.repository.UserRepository;
import com.progressoft.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JdbcWalletRepositoryIT extends JdbcRepositoryMockDb {

    private WalletRepository walletRepository;
    private UserRepository userRepository;
    private User testUser;

    @BeforeEach
    void setUp() throws Exception {
        walletRepository = new JdbcWalletRepository(connection);
        userRepository = new JdbcUserRepository(connection);

        testUser = new User("tester", "test@progressoft.com", "pass");
        userRepository.saveUser(testUser);
    }

    @Test
    @DisplayName("Test 1: Save wallet and check auto-generated ID")
    void givenValidWallet_whenSaved_thenIdIsGenerated() {
        Wallet wallet = new Wallet(testUser.getId(), new BigDecimal("100.00"), "JOD");

        walletRepository.saveWallet(wallet);

        assertNotNull(wallet.getId());
        assertTrue(wallet.getId() > 0);
    }

    @Test
    @DisplayName("Test 2: Retrieve wallet by user ID")
    void givenExistingWallet_whenFetchedByUserId_thenReturnsMatchingWallet() {
        Wallet wallet = new Wallet(testUser.getId(), new BigDecimal("250.00"), "JOD");
        walletRepository.saveWallet(wallet);

        Long userId = wallet.getUserId();

        Optional<Wallet> found = walletRepository.findWalletbyUserId(userId);

        assertTrue(found.isPresent());
        assertEquals(testUser.getId(), found.get().getUserId());
        assertEquals(0, new BigDecimal("250.00").compareTo(found.get().getBalance()));
    }

    @Test
    @DisplayName("Test 3: Update wallet balance")
    void givenExistingWallet_whenBalanceIsUpdated_thenBalanceReflectsChanges() {
        Wallet wallet = new Wallet(testUser.getId(), new BigDecimal("50.00"), "JOD");
        walletRepository.saveWallet(wallet);

        BigDecimal balanceToAdd = new BigDecimal("100.00");
        walletRepository.updateBalance(wallet, balanceToAdd);

        Optional<Wallet> updated = walletRepository.findWalletbyUserId(wallet.getUserId());

        assertTrue(updated.isPresent());
        assertEquals(0, new BigDecimal("100.00").compareTo(updated.get().getBalance()));
    }
}