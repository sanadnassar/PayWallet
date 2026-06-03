package com.progressoft.service;

import com.progressoft.domain.Transaction;
import com.progressoft.domain.User;
import com.progressoft.domain.Wallet;
import com.progressoft.repository.TransactionRepository;
import com.progressoft.repository.UserRepository;
import com.progressoft.repository.WalletRepository;
import com.progressoft.service.exception.InsufficientFundsException;
import com.progressoft.service.exception.SelfTransferException;
import com.progressoft.service.exception.WalletNotFoundException;
import com.progressoft.service.implementation.WalletServiceImpl;
import com.progressoft.service.charge.TransferCharges;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class WalletServiceTest {

    private WalletRepository walletRepository;
    private TransactionRepository transactionRepository;
    private Connection connection;
    private WalletServiceImpl walletService;
    private UserRepository userRepository;
    private TransferCharges transferCharges;

    @BeforeEach
    void setUp() {
        walletRepository = mock(WalletRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        userRepository = mock(UserRepository.class);
        connection = mock(Connection.class);
        transferCharges = mock(TransferCharges.class);

        walletService = new WalletServiceImpl(walletRepository, userRepository, transactionRepository, connection);
    }

    @Test
    @DisplayName("Deposit: Should increase balance correctly and save transaction")
    void givenExistingWalletAndPositiveAmount_whenDepositFunds_thenBalanceIncreasesAndTransactionSaved() {
        Long id = 1L;
        BigDecimal initialBalance = new BigDecimal("100.00");
        BigDecimal depositAmount = new BigDecimal("50.00");
        Wallet mockWallet = new Wallet(id, initialBalance, "JOD");

        when(walletRepository.findWalletbyUserId(id)).thenReturn(Optional.of(mockWallet));

        walletService.depositFunds(id, depositAmount);

        verify(walletRepository).updateBalance(mockWallet, new BigDecimal("150.00"));
        verify(transactionRepository).saveTransaction(any(Transaction.class));
    }

    @Test
    @DisplayName("Deposit: Should throw Exception for negative amounts")
    void givenNegativeAmount_whenDepositFunds_thenThrowsInsufficientFundsException() {
        Long id = 1L;

        InsufficientFundsException exception = assertThrows(InsufficientFundsException.class, () -> {
            walletService.depositFunds(id, new BigDecimal("-50.00"));
        });

        assertEquals("Amount of money must be positive!", exception.getMessage());
        verify(walletRepository, never()).findWalletbyUserId(anyLong());
        verify(walletRepository, never()).updateBalance(any(), any());
    }


    @Test
    @DisplayName("Withdraw: Should decrease balance when funds are available")
    void givenExistingWalletAndSufficientFunds_whenWithdrawFunds_thenBalanceDecreasesAndTransactionSaved() {
        Long id = 1L;
        BigDecimal initialBalance = new BigDecimal("100.00");
        BigDecimal withdrawAmount = new BigDecimal("40.00");
        Wallet mockWallet = new Wallet(id, initialBalance, "JOD");

        when(walletRepository.findWalletbyUserId(id)).thenReturn(Optional.of(mockWallet));
        walletService.withdrawFunds(id, withdrawAmount);

        verify(walletRepository).updateBalance(mockWallet, new BigDecimal("60.00"));
        verify(transactionRepository).saveTransaction(any(Transaction.class));
    }

    @Test
    @DisplayName("Withdraw: Should throw Exception when balance is too low")
    void givenInsufficientFunds_whenWithdrawFunds_thenThrowsInsufficientFundsException() {
        Long id = 1L;
        Wallet mockWallet = new Wallet(id, new BigDecimal("10.00"), "JOD");
        when(walletRepository.findWalletbyUserId(id)).thenReturn(Optional.of(mockWallet));

        assertThrows(InsufficientFundsException.class, () -> {
            walletService.withdrawFunds(id, new BigDecimal("50.00"));
        });

        verify(walletRepository, never()).updateBalance(any(Wallet.class), any());
    }

    @Test
    @DisplayName("Withdraw: Should throw Exception for negative amounts")
    void givenNegativeAmount_whenWithdrawFunds_thenThrowsInsufficientFundsException() {
        Long id = 1L;
        Wallet mockWallet = new Wallet(id, new BigDecimal("100.00"), "JOD");
        when(walletRepository.findWalletbyUserId(id)).thenReturn(Optional.of(mockWallet));

        InsufficientFundsException exception = assertThrows(InsufficientFundsException.class, () -> {
            walletService.withdrawFunds(id, new BigDecimal("-50.00"));
        });

        assertEquals("Amount of money must be positive!", exception.getMessage());
        verify(walletRepository, never()).updateBalance(any(), any());
    }

    @Test
    @DisplayName("Transfer: Should move money from one wallet to another (no transfer fee)")
    void givenTwoValidWalletsAndSufficientFunds_whenTransferFundsNoFee_thenBalancesUpdateAndTransactionSaved() {
        Long fromId = 1L;
        Long toId = 2L;
        BigDecimal transferAmount = new BigDecimal("25.00");

        Wallet fromWallet = new Wallet(fromId, new BigDecimal("100.00"), "JOD");
        Wallet toWallet = new Wallet(toId, new BigDecimal("50.00"), "JOD");

        when(walletRepository.findWalletbyUserId(fromId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findWalletbyUserId(toId)).thenReturn(Optional.of(toWallet));

        when(transferCharges.calculateDeduction(transferAmount)).thenReturn(transferAmount);

        walletService.transferFunds(fromId, toId, transferAmount);

        verify(walletRepository).updateBalance(fromWallet, new BigDecimal("75.00"));
        verify(walletRepository).updateBalance(toWallet, new BigDecimal("75.00"));
    }


    @Test
    @DisplayName("Transfer: Should move money with no fee (amount < 500)")
    void givenTier1Transfer_whenTransferFunds_thenBalancesUpdateWithNoFee() {
        Long fromId = 1L;
        Long toId = 2L;
        BigDecimal transferAmount = new BigDecimal("25.00"); // Tier 1 bracket

        Wallet fromWallet = new Wallet(fromId, new BigDecimal("100.00"), "JOD");
        Wallet toWallet = new Wallet(toId, new BigDecimal("50.00"), "JOD");

        when(walletRepository.findWalletbyUserId(fromId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findWalletbyUserId(toId)).thenReturn(Optional.of(toWallet));

        walletService.transferFunds(fromId, toId, transferAmount);

        verify(walletRepository).updateBalance(fromWallet, new BigDecimal("75.00"));
        verify(walletRepository).updateBalance(toWallet, new BigDecimal("75.00"));
    }

    @Test
    @DisplayName("Transfer: Should apply percentage fee (amount > 10000")
    void givenTier3Transfer_whenTransferFunds_thenBalancesUpdateWithPercentageFee() {
        Long fromId = 1L;
        Long toId = 2L;
        BigDecimal transferAmount = new BigDecimal("20000.00"); // Tier 3 bracket

        Wallet fromWallet = new Wallet(fromId, new BigDecimal("30000.00"), "JOD");
        Wallet toWallet = new Wallet(toId, new BigDecimal("0.00"), "JOD");

        when(walletRepository.findWalletbyUserId(fromId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findWalletbyUserId(toId)).thenReturn(Optional.of(toWallet));

        walletService.transferFunds(fromId, toId, transferAmount);

        verify(walletRepository).updateBalance(fromWallet, new BigDecimal("9995.40"));
        verify(walletRepository).updateBalance(toWallet, new BigDecimal("20000.00"));
    }

    @Test
    @DisplayName("Deposit: Throw exception when wallet is missing")
    void givenNonExistentWallet_whenDepositFunds_thenThrowsWalletNotFoundException() {
        Long invalidWalletId = 99L;
        BigDecimal amount = new BigDecimal("100.00");
        when(walletRepository.findWalletbyUserId(invalidWalletId)).thenReturn(Optional.empty());

        assertThrows(WalletNotFoundException.class, () -> {
            walletService.depositFunds(invalidWalletId, amount);
        });
    }

    @Test
    @DisplayName("Transfer: Should throw Exception when balance covers amount but NOT the fee")
    void givenBalanceSufficientForAmountButNotFee_whenTransferFunds_thenThrowsInsufficientFundsException() {
        Long fromId = 1L;
        Long toId = 2L;
        BigDecimal transferAmount = new BigDecimal("6000.00"); // Generates a 5 JOD fee
        Wallet fromWallet = new Wallet(fromId, new BigDecimal("6000.00"), "JOD");
        Wallet toWallet = new Wallet(toId, new BigDecimal("50.00"), "JOD");

        when(walletRepository.findWalletbyUserId(fromId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findWalletbyUserId(toId)).thenReturn(Optional.of(toWallet));

        assertThrows(InsufficientFundsException.class, () -> {
            walletService.transferFunds(fromId, toId, transferAmount);
        });

        verify(walletRepository, never()).updateBalance(any(Wallet.class), any(BigDecimal.class));
        verify(transactionRepository, never()).saveTransaction(any(Transaction.class));
    }

    @Test
    @DisplayName("Transfer: Should throw Exception for negative amounts")
    void givenNegativeAmount_whenTransferFunds_thenThrowsInsufficientFundsException() {
        Exception exception = assertThrows(InsufficientFundsException.class, () -> {
            walletService.transferFunds(1L, 2L, new BigDecimal("-10.00"));
        });

        assertEquals("Amount of money should be positive!", exception.getMessage());
    }

    @Test
    @DisplayName("Transfer: Should throw SelfTransferException when IDs are the same")
    void givenSameSenderAndReceiverIds_whenTransferFunds_thenThrowsSelfTransferException() {
        Long accountId = 1L;
        SelfTransferException exception = assertThrows(SelfTransferException.class, () -> {
            walletService.transferFunds(accountId, accountId, new BigDecimal("50.00"));
        });
        assertEquals("Invalid not allowed to transfer money to same account!", exception.getMessage());

        verify(walletRepository, never()).findWalletbyUserId(anyLong());
        verify(walletRepository, never()).updateBalance(any(), any());
        verify(transactionRepository, never()).saveTransaction(any());
    }

    @Test
    @DisplayName("Get Balance: Should return the correct balance for a user")
    void givenExistingWallet_whenGetBalance_thenReturnsCorrectBalance() {
        Long id = 1L;
        BigDecimal currentBalance = new BigDecimal("120.50");
        Wallet mockWallet = new Wallet(id, currentBalance, "JOD");

        when(walletRepository.findWalletbyUserId(id)).thenReturn(Optional.of(mockWallet));
        BigDecimal result = walletService.getBalance(id);
        assertEquals(currentBalance, result);
    }

    @Test
    @DisplayName("Transfer: Should apply a fixed fee of 5 (amount between 5-10K")
    void givenTier2Transfer_whenTransferFunds_thenBalancesUpdateWithFixedFee() {
        Long fromId = 1L;
        Long toId = 2L;
        BigDecimal transferAmount = new BigDecimal("6000.00"); // Tier 2 bracket

        Wallet fromWallet = new Wallet(fromId, new BigDecimal("10000.00"), "JOD");
        Wallet toWallet = new Wallet(toId, new BigDecimal("0.00"), "JOD");

        when(walletRepository.findWalletbyUserId(fromId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findWalletbyUserId(toId)).thenReturn(Optional.of(toWallet));

        walletService.transferFunds(fromId, toId, transferAmount);

        verify(walletRepository).updateBalance(fromWallet, new BigDecimal("3995.00"));
        verify(walletRepository).updateBalance(toWallet, new BigDecimal("6000.00"));
    }

    @Test
    @DisplayName("Should throw WalletNotFoundException when wallet does not exist")
    void givenNonExistentWalletId_whenGetBalance_thenThrowsWalletNotFoundException() {
        when(walletRepository.findWalletbyUserId(anyLong())).thenReturn(Optional.empty());
        assertThrows(WalletNotFoundException.class, () -> {
            walletService.getBalance(99L);
        });
    }

    @Test
    @DisplayName("Register: Throw exception when username is already taken")
    void givenExistingUsername_whenRegisterAccount_thenThrowsRuntimeException() {
        String duplicateUsername = "takenUser";
        User mockUser = new User(duplicateUsername, "dummy@email.com", "pass");
        when(userRepository.findUserByUsername(duplicateUsername)).thenReturn(Optional.of(mockUser));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            walletService.registerAccount(duplicateUsername, "new@email.com", "pass");
        });
        assertEquals("Username is not available!", exception.getMessage());
    }

    @Test
    @DisplayName("History: Throw exception when wallet is missing")
    void givenUserWithNoWallet_whenTransactionHistory_thenThrowsWalletNotFoundException() {
        Long userId = 1L;
        when(walletRepository.findWalletbyUserId(userId)).thenReturn(Optional.empty());

        assertThrows(WalletNotFoundException.class, () -> {
            walletService.transactionHistory(userId);
        });
    }

    @Test
    @DisplayName("Register: Rollback transaction on database crash")
    void givenDatabaseError_whenRegisterAccount_thenRollsBackAndThrowsException() throws Exception {

        String username = "newUser";
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());
        doThrow(new SQLException("Mock Database Failure")).when(connection).setAutoCommit(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            walletService.registerAccount(username, "email@test.com", "pass");
        });
        assertTrue(exception.getMessage().contains("Registration failed"));
    }

    @Test
    @DisplayName("Login: Return user ID on successful login")
    void givenValidCredentials_whenLoginAccount_thenReturnsUserId() {

        String username = "sanad";
        String password = "mySecretPassword";
        User mockUser = new User(username, "sanad@email.com", password);

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(mockUser));

        Long resultId = walletService.loginAccount(username, password);

        assertEquals(mockUser.getId(), resultId);
    }
}