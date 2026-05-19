package com.progressoft;

import com.progressoft.cli.WalletCLI;
import com.progressoft.repository.jdbc.JdbcTransactionRepository;
import com.progressoft.repository.jdbc.JdbcUserRepository;
import com.progressoft.repository.jdbc.JdbcWalletRepository;
import com.progressoft.repository.jdbc.utils.DatabaseConfig;
import com.progressoft.service.charge.TransferCharges;
import com.progressoft.service.implementation.WalletServiceImpl;

import java.math.BigDecimal;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("Starting PayWallet application...");
            System.out.println("Connecting to database...");

            Connection connection = DatabaseConfig.getConnection();

            JdbcUserRepository userRepository = new JdbcUserRepository(connection);
            JdbcWalletRepository walletRepository = new JdbcWalletRepository(connection);
            JdbcTransactionRepository transactionRepository = new JdbcTransactionRepository(connection);

            TransferCharges transferCharges = new TransferCharges() {
                @Override
                public BigDecimal calculateDeduction(BigDecimal transferAmount) {
                    return transferAmount.add(new BigDecimal("2.00"));
                }
            };

            WalletServiceImpl walletService = new WalletServiceImpl(
                    walletRepository,
                    userRepository,
                    transactionRepository,
                    connection,
                    transferCharges
            );

            WalletCLI cli = new WalletCLI(walletService);
            System.out.println("Initialization complete!\n");
            cli.start();

        } catch (Exception e) {
            System.err.println("\n[FATAL ERROR] Failed to start the application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}