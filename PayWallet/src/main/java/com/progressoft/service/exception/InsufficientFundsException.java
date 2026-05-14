package com.progressoft.service.exception;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException() {
        super("Insufficient funds in the balance to do the operation!");
    }

    public InsufficientFundsException(String e) {
        super(e);
    }
}
