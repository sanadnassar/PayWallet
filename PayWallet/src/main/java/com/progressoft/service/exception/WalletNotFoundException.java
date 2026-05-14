package com.progressoft.service.exception;

public class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException() {
        super("Wallet was not found in the database!");
    }
}
