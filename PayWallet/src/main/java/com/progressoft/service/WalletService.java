package com.progressoft.service;

import com.progressoft.domain.Transaction;
import com.progressoft.domain.User;
import com.progressoft.domain.Wallet;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface WalletService {
    void depositFunds(Long walletId, BigDecimal transactionAmount);
    void withdrawFunds(Long walletId, BigDecimal transactionAmount);
    void transferFunds(Long fromWalletId, Long toWalletId, BigDecimal transactionAmount);
    BigDecimal getBalance(Long walletId);

    User registerAccount(String username, String password, String email);
    Long loginAccount(String username, String password);
    List<Transaction> transactionHistory(Long userId);
}
