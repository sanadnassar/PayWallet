package com.progressoft.repository;
import com.progressoft.domain.Wallet;
import java.util.Optional;

public interface WalletRepository {
    Wallet saveWallet(Wallet wallet);
    Optional<Wallet> findWalletbyUserId(long id);
    void updateBalance(long balance);
}
