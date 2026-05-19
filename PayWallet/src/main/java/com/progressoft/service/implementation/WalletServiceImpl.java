package com.progressoft.service.implementation;

import com.progressoft.domain.Transaction;
import com.progressoft.domain.TransactionStatus;
import com.progressoft.domain.Wallet;
import com.progressoft.domain.User;
import com.progressoft.repository.WalletRepository;
import com.progressoft.service.WalletService;

import com.progressoft.service.charge.TransferCharges;

import com.progressoft.repository.UserRepository;
import com.progressoft.repository.TransactionRepository;

import com.progressoft.service.exception.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.progressoft.domain.TransactionStatus.COMPLETED;
import static com.progressoft.domain.TransactionType.*;

public class WalletServiceImpl implements WalletService {


    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final Connection connection;

    private final TransferCharges transferCharges;

    public WalletServiceImpl(WalletRepository walletRepository, UserRepository userRepository,
                             TransactionRepository transactionRepository, Connection connection, TransferCharges transferCharges) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.connection = connection;
        this.transferCharges = transferCharges;
    }

    @Override
    public void depositFunds(Long walletId, BigDecimal transactionAmount) {
        if (transactionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InsufficientFundsException("Amount of money must be positive!");
        }
        Optional<Wallet> walletOptional = walletRepository.findWalletbyUserId(walletId);
        if (walletOptional.isEmpty()) {
            throw new WalletNotFoundException();
        }
        Wallet wallet = walletOptional.get();

        BigDecimal newBalance = wallet.getBalance().add(transactionAmount);

        walletRepository.updateBalance(wallet, newBalance);

        Transaction newTransaction = Transaction.builder().toWalletId(walletId).amount(transactionAmount)
                .type(DEPOSIT).status(COMPLETED).createdAt(LocalDateTime.now()).build();

        transactionRepository.saveTransaction(newTransaction);
    }

    @Override
    public void withdrawFunds(Long walletId, BigDecimal transactionAmount) {
        Optional<Wallet> wallet = walletRepository.findWalletbyUserId(walletId);
        if (wallet.isEmpty()) throw new WalletNotFoundException();
        if (transactionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InsufficientFundsException("Amount of money must be positive!");
        }


        BigDecimal walletBalance = wallet.get().getBalance();

        if (transactionAmount.compareTo(walletBalance) > 0) {
            throw new InsufficientFundsException();
        }


        walletBalance = walletBalance.subtract(transactionAmount);

        walletRepository.updateBalance(wallet.get(), walletBalance);

        Transaction newTransaction = Transaction.builder().fromWalletId(walletId).amount(transactionAmount)
                .type(WITHDRAWAL).status(COMPLETED).createdAt(LocalDateTime.now()).build();

        transactionRepository.saveTransaction(newTransaction);
    }


    @Override
    public void transferFunds(Long fromWalletId, Long toWalletId, BigDecimal transactionAmount) {
        validateTransferRequest(fromWalletId, toWalletId, transactionAmount);

        try {
            connection.setAutoCommit(false);
            executeTransferLogic(fromWalletId, toWalletId, transactionAmount);
            connection.commit();
        } catch (RuntimeException e) {
            System.out.println("Error caught: " + e.getMessage());
            throw e;
        } catch (SQLException e) {
            rollbackQuietly();
            System.out.println("Error caught: " + e.getMessage());
            throw new RuntimeException("Database error during transfer", e);
        } finally {
            restoreAutoCommit();
        }
    }

    @Override
    public BigDecimal getBalance(Long walletId) {
        Optional<Wallet> wallet = walletRepository.findWalletbyUserId(walletId);
        if (wallet.isEmpty()) {
            throw new WalletNotFoundException();
        }
        return wallet.get().getBalance();

    }

    public User registerAccount(String username, String email, String password) {

        if (userRepository.findUserByUsername(username).isPresent()) {
            throw new RuntimeException("Username is not available!");
        }

        User user = new User(username, email, password);
        try {
            connection.setAutoCommit(false);
            userRepository.saveUser(user);

            Wallet wallet = new Wallet(user.getId(), BigDecimal.ZERO, "JOD");
            walletRepository.saveWallet(wallet);

            connection.commit();
            return user;
        } catch (SQLException e) {
            rollbackQuietly();
            throw new RuntimeException("Registration failed: " + e.getMessage(), e);
        } finally {
            restoreAutoCommit();
        }
    }

    public Long loginAccount(String username, String password) {
        User user = userRepository.findUserByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        System.out.println("[DEBUG] Database thinks the password is: " + user.getPasswordHash());
        System.out.println("[DEBUG] Database thinks the email is: " + user.getEmail());
        System.out.println("[DEBUG] You typed the password: " + password);


        if (!user.getPasswordHash().equals(password)) {
            throw new RuntimeException("Incorrect password");
        }
        return user.getId();
    }

    public List<Transaction> transactionHistory(Long userId) {
        Optional<Wallet> optionalWallet = walletRepository.findWalletbyUserId(userId);
        if (optionalWallet.isEmpty()) {
            throw new WalletNotFoundException();
        }

        Wallet wallet = optionalWallet.get();

        return transactionRepository.walletTransactions(wallet);
    };


    private void validateTransferRequest(Long fromId, Long toId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InsufficientFundsException("Amount of money should be positive!");
        }
        if (fromId.equals(toId)) {
            throw new SelfTransferException();
        }
    }

    private void executeTransferLogic(Long fromId, Long toId, BigDecimal amount) {
        Wallet fromWallet = getWalletOrThrow(fromId);
        Wallet toWallet = getWalletOrThrow(toId);

        BigDecimal totalDeduction = transferCharges.calculateDeduction(amount);

        if (totalDeduction.compareTo(fromWallet.getBalance()) > 0) {
            throw new InsufficientFundsException();
        }

        walletRepository.updateBalance(fromWallet, fromWallet.getBalance().subtract(totalDeduction));
        walletRepository.updateBalance(toWallet, toWallet.getBalance().add(amount));

        saveTransferRecord(fromId, toId, amount);
    }

    private Wallet getWalletOrThrow(Long walletId) {
        return walletRepository.findWalletbyUserId(walletId)
                .orElseThrow(WalletNotFoundException::new);
    }

    private void saveTransferRecord(Long fromId, Long toId, BigDecimal amount) {
        Transaction transaction = Transaction.builder()
                .fromWalletId(fromId)
                .toWalletId(toId)
                .amount(amount)
                .type(TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.saveTransaction(transaction);
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void restoreAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
