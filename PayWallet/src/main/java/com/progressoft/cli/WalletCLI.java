package com.progressoft.cli;

import com.progressoft.domain.Transaction;
import com.progressoft.domain.User;
import com.progressoft.service.WalletService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class WalletCLI {

    private final WalletService walletService;
    private final Scanner scanner;
    private Long loggedInUserId = null;

    public WalletCLI(WalletService walletService) {
        this.walletService = walletService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        System.out.println("---- Welcome to PayWallet ----");

        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    register();
                } else if (choice.equals("2")) {
                    login();
                } else if (choice.equals("3")) {
                    deposit();
                } else if (choice.equals("4")) {
                    withdraw();
                } else if (choice.equals("5")) {
                    transfer();
                } else if (choice.equals("6")) {
                    viewHistory();
                } else if (choice.equals("q") || choice.equals("Q")) {
                    System.out.println("Thank you for using PayWallet. Goodbye!");
                    running = false;
                } else {
                    System.out.println("Invalid choice. Please enter a number between 1 and 7.");
                }
            } catch (Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage() + "\n");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n---- Main Menu ----");
        if (loggedInUserId == null) {
            System.out.println("Status: Not Logged In");
        } else {
            System.out.println("Status: Logged In as User ID: " + loggedInUserId);
            System.out.println("Current Balance: " + walletService.getBalance(loggedInUserId) + " JOD");
        }
        System.out.println("\n1. Register a new account");
        System.out.println("2. Log in to an existing account");
        System.out.println("3. Deposit money");
        System.out.println("4. Withdraw money");
        System.out.println("5. Transfer money");
        System.out.println("6. View transaction history");
        System.out.println("q. Exit");
    }

    private void register() {
        System.out.print("Enter a new username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter your email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter a password: ");
        String password = scanner.nextLine().trim();

        User newUser = walletService.registerAccount(username, password, email);
        System.out.println("Registration successful! Your User ID is: " + newUser.getId());
    }

    private void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        this.loggedInUserId = walletService.loginAccount(username, password);
        System.out.println("Successfully logged in!");
    }

    private void deposit() {
        requireLogin();
        System.out.print("Enter amount to deposit: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

        walletService.depositFunds(loggedInUserId, amount);
        System.out.println("Deposit successful!");
    }

    private void withdraw() {
        requireLogin();
        System.out.print("Enter amount to withdraw: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

        walletService.withdrawFunds(loggedInUserId, amount);
        System.out.println("Withdrawal successful!");
    }

    private void transfer() {
        requireLogin();
        System.out.print("Enter the User ID of the recipient: ");
        Long targetId = Long.parseLong(scanner.nextLine().trim());

        System.out.print("Enter amount to transfer: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

        walletService.transferFunds(loggedInUserId, targetId, amount);
        System.out.println("Transfer successful!");
    }

    private void viewHistory() {
        requireLogin();
        List<Transaction> history = walletService.transactionHistory(loggedInUserId);

        System.out.println("\n--- Transaction History ---");
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.printf("%-5s | %-12s | %-10s | %-10s | %-20s%n", "ID", "Type", "Amount", "Status", "Date");
        System.out.println("-".repeat(65));

        for (Transaction t : history) {
            System.out.printf("%-5d | %-12s | %-10.2f | %-10s | %-20s%n",
                    t.getId(),
                    t.getType(),
                    t.getAmount(),
                    t.getStatus(),
                    t.getCreatedAt().toString().replace("T", " ").substring(0, 19));
        }
    }

    private void requireLogin() {
        if (loggedInUserId == null) {
            throw new RuntimeException("You must be logged in to perform this action!");
        }
    }
}