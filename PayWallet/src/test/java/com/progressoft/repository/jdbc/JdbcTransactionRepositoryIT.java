package com.progressoft.repository.jdbc;

import com.progressoft.domain.*;
import com.progressoft.repository.TransactionRepository;
import com.progressoft.repository.UserRepository;
import com.progressoft.repository.WalletRepository;
import com.progressoft.repository.jdbc.utils.DatabaseConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JdbcTransactionRepositoryIT {

    private TransactionRepository transactionRepository;
    private WalletRepository walletRepository;
    private UserRepository userRepository;
    private Wallet sourceWallet;
    private Wallet targetWallet;

    private Connection connection;

    @BeforeEach
    void setUp() throws Exception {

        this.connection = DatabaseConfig.getConnection();

        transactionRepository = new JdbcTransactionRepository(connection);
        walletRepository = new JdbcWalletRepository(connection);
        userRepository = new JdbcUserRepository(connection);

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE transactions, wallets, users RESTART IDENTITY CASCADE");
        }

        User user = new User("tester", "test@progressoft.com", "pass");
        userRepository.saveUser(user);

        sourceWallet = new Wallet(user.getId(), new BigDecimal("500.00"), "JOD");
        targetWallet = new Wallet(user.getId(), new BigDecimal("100.00"), "JOD");

        walletRepository.saveWallet(sourceWallet);
        walletRepository.saveWallet(targetWallet);
    }

    @Test
    @DisplayName("Test 1: Save transaction and check auto-generated ID")
    void saveTransactionTest() {
        Transaction transaction = Transaction.builder()
                .fromWalletId(sourceWallet.getId())
                .toWalletId(targetWallet.getId())
                .amount(new BigDecimal("50.00"))
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.saveTransaction(transaction);

        assertNotNull(transaction.getId());
        assertTrue(transaction.getId() > 0);
    }

    @Test
    @DisplayName("Test 2: Retrieve user transactions for a specific wallet")
    void userTransactionsTest() {
        Transaction t1 = Transaction.builder()
                .fromWalletId(sourceWallet.getId())
                .toWalletId(targetWallet.getId())
                .amount(new BigDecimal("10.00"))
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        Transaction t2 = Transaction.builder()
                .fromWalletId(targetWallet.getId())
                .toWalletId(sourceWallet.getId())
                .amount(new BigDecimal("20.00"))
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .createdAt(LocalDateTime.now().plusMinutes(1))
                .build();

        transactionRepository.saveTransaction(t1);
        transactionRepository.saveTransaction(t2);

        List<Transaction> transactions = transactionRepository.userTransactions(sourceWallet);

        assertEquals(2, transactions.size());
        assertEquals(sourceWallet.getId(), transactions.get(0).getToWalletId());
        assertEquals(sourceWallet.getId(), transactions.get(1).getFromWalletId());
    }
}