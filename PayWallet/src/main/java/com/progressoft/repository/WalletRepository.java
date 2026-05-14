package com.progressoft.repository;
import com.progressoft.domain.Wallet;

import java.math.BigDecimal;
import java.util.Optional;

public interface WalletRepository {
    Wallet saveWallet(Wallet wallet);
    Optional<Wallet> findWalletbyUserId(Long userId);
    void updateBalance(Wallet wallet, BigDecimal balance);
}
