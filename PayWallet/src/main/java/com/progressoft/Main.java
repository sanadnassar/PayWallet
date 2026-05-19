package com.progressoft;

import com.progressoft.cli.WalletCLI;
import com.progressoft.repository.jdbc.JdbcTransactionRepository;
import com.progressoft.repository.jdbc.JdbcUserRepository;
import com.progressoft.repository.jdbc.JdbcWalletRepository;
import com.progressoft.repository.jdbc.utils.DatabaseConfig;
import com.progressoft.service.charge.FixedFeeImpl;
import com.progressoft.service.charge.NoChargeImpl;
import com.progressoft.service.charge.PercentageFeeImpl;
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

            TransferCharges transferCharges = new PercentageFeeImpl(new BigDecimal("5.00"));
//            TransferCharges transferCharges = new NoChargeImpl();
//            TransferCharges transferCharges = new FixedFeeImpl(new BigDecimal("5.00"));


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