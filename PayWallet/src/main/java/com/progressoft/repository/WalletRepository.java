package com.progressoft.repository;
import com.progressoft.domain.Wallet;
import java.util.Optional;

public interface WalletRepository {
    void saveWallet(Wallet wallet);
    Optional<Wallet> findWalletbyUserId(long id);
    Optional<Wallet> findWalletByUsername(String username);
}
