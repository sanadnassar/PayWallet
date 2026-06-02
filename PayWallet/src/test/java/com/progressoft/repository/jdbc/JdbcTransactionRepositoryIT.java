package com.progressoft.repository.jdbc;

import com.progressoft.domain.*;
import com.progressoft.repository.*;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class JdbcTransactionRepositoryIT extends JdbcRepositoryMockDb {

    private TransactionRepository transactionRepository;
    private WalletRepository walletRepository;
    private UserRepository userRepository;

    private Wallet sourceWallet;
    private Wallet targetWallet;

    @BeforeEach
    void setUp() throws Exception {
        transactionRepository = new JdbcTransactionRepository(connection);
        walletRepository = new JdbcWalletRepository(connection);
        userRepository = new JdbcUserRepository(connection);

        User user = new User("tester", "test@progressoft.com", "pass");
        userRepository.saveUser(user);

        sourceWallet = new Wallet(user.getId(), new BigDecimal("500.00"), "JOD");
        targetWallet = new Wallet(user.getId(), new BigDecimal("100.00"), "JOD");

        walletRepository.saveWallet(sourceWallet);
        walletRepository.saveWallet(targetWallet);
    }

    @Test
    @DisplayName("Test 1: Save transaction and check auto-generated ID")
    void givenValidTransaction_whenSaved_thenIdIsGenerated() {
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
    void givenWalletWithTransactions_whenFetched_thenReturnsAllMatchingTransactions() {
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

        List<Transaction> transactions = transactionRepository.walletTransactions(sourceWallet);

        assertEquals(2, transactions.size());
        assertTrue(transactions.stream().anyMatch(t -> t.getAmount().compareTo(new BigDecimal("10.00")) == 0));
    }
}